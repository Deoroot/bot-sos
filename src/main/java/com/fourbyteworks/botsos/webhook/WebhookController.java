package com.fourbyteworks.botsos.webhook;

import com.fourbyteworks.botsos.bot.BotService;
import com.fourbyteworks.botsos.bot.SessionStore;
import com.fourbyteworks.botsos.bot.dto.BotReply;
import com.fourbyteworks.botsos.bot.dto.IncomingMessage;
import com.fourbyteworks.botsos.config.WhatsAppProps;
import com.fourbyteworks.botsos.domain.EvidenciaStorage;
import com.fourbyteworks.botsos.service.ReportService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@RestController
@RequestMapping("/webhook")
public class WebhookController {

	private static final Logger log = LoggerFactory.getLogger(WebhookController.class);
	
  private final BotService bot;
  private final EvidenciaStorage evidenciaStorage;
  private final SessionStore sessions;
  private final ReportService reportService;
  private final WhatsAppService wa;
  private final WhatsAppProps props;

  public WebhookController(BotService bot,
                           EvidenciaStorage evidenciaStorage,
                           SessionStore sessions,
                           ReportService reportService,
                           WhatsAppService wa,
                           WhatsAppProps props) {
    this.bot = bot;
    this.evidenciaStorage = evidenciaStorage;
    this.sessions = sessions;
    this.reportService = reportService;
    this.wa = wa;
    this.props = props;
  }

  // Verificación oficial de Meta (GET)
  @GetMapping("/whatsapp")
  public ResponseEntity<String> verify(
      @RequestParam(name="hub.mode", required=false) String mode,
      @RequestParam(name="hub.challenge", required=false) String challenge,
      @RequestParam(name="hub.verify_token", required=false) String token
  ){
	  log.info("[WA VERIFY] mode={} token={}", mode, token);
	  if ("subscribe".equals(mode) && Objects.equals(props.getVerifyToken(), token)) {
	    log.info("[WA VERIFY] OK — challenge devuelto");
	    return ResponseEntity.ok(challenge != null ? challenge : "");
	  }
	  log.warn("[WA VERIFY] FAIL — token no coincide");
	  return ResponseEntity.status(403).build();
	}

  // Entrada real (POST) con validación de firma de Meta
  @PostMapping(value="/whatsapp", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> receive(
      @RequestHeader(name="X-Hub-Signature-256", required=false) String sig,
      @RequestBody String raw
  ) throws Exception {
	  if (!WaSig.verify(props.getAppSecret(), raw, sig)) {
		    log.warn("[WA RX] Firma inválida — rechazando 403");
		    return ResponseEntity.status(403).build();
		  }

		  log.info("[WA RX] raw={}...", raw.length() > 1000 ? raw.substring(0,1000)+"..." : raw);

    var om = new com.fasterxml.jackson.databind.ObjectMapper();
    var root = om.readTree(raw);
    var entries = root.path("entry");
    for (var entry : entries) {
      var changes = entry.path("changes");
      for (var ch : changes) {
        var value = ch.path("value");
        var messages = value.path("messages");
        if (messages.isMissingNode() || !messages.isArray()) continue;

        for (var m : messages) {
          String from = m.path("from").asText();
          String type = m.path("type").asText();
          
          log.info("[WA RX] from={} type={}", from, type);
          
          switch (type) {
            case "text" -> {
              String body = m.path("text").path("body").asText();
              BotReply reply = bot.onSimulated(IncomingMessage.text(from, body));
              String out = reply.text();
              if (reply.quickReplies()!=null && !reply.quickReplies().isEmpty()) {
                out += "\n\nOpciones:\n- " + String.join("\n- ", reply.quickReplies());
              }
              log.info("[WA TX] -> {} body='{}'", from, out);
              wa.sendText(from, out);
            }
            case "location" -> {
              var loc = m.path("location");
              Double lat = loc.hasNonNull("latitude")  ? loc.get("latitude").asDouble()  : null;
              Double lng = loc.hasNonNull("longitude") ? loc.get("longitude").asDouble() : null;
              BotReply reply = bot.onSimulated(IncomingMessage.location(from, lat, lng));
              log.info("[WA TX] -> {} body='{}'", from, reply.text());
              wa.sendText(from, reply.text());
            }
            case "image", "video", "audio", "document" -> {
              String mediaId   = m.path(type).path("id").asText();
              String mime      = m.path(type).path("mime_type").asText(null);
              String suggested = m.path(type).path("filename").asText(type + ".bin");

              String mediaUrl = wa.getMediaUrl(mediaId);
              byte[] bytes    = wa.downloadFromUrl(mediaUrl);

              MultipartFile mf = new InMemoryMultipartFile("files", suggested, mime, bytes);

              var session = sessions.getOrCreate(from);
              Long rid = session.getReporteId();
              if (rid == null) {
                rid = reportService.crearBorrador(from);
                session.setReporteId(rid);
                if (session.getStepCode()==null) session.setStepCode("TIPO");
                sessions.save(session);
              }

              EvidenciaStorage.StoredFile stored = evidenciaStorage.store(mf, rid);
              var storedList = java.util.Collections.singletonList(stored);

              BotReply reply = bot.onEvidenceUploaded(from, storedList);
              wa.sendText(from, reply.text());
            }
            default -> wa.sendText(from, "Mensaje recibido.");
          }
        }
      }
    }
    return ResponseEntity.ok().build();
  }

  // Simuladores (sin cambios)
  @PostMapping("/test")
  public ResponseEntity<BotReply> simulate(@RequestBody IncomingMessage msg) {
    return ResponseEntity.ok(bot.onSimulated(msg));
  }

  @PostMapping(value = "/test-media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<BotReply> simulateMedia(@RequestParam("phone") String phone,
                                                @RequestParam("files") MultipartFile[] files) throws Exception {
    var session = sessions.getOrCreate(phone);
    Long rid = session.getReporteId();
    if (rid == null) {
      rid = reportService.crearBorrador(phone);
      session.setReporteId(rid);
      if (session.getStepCode() == null) session.setStepCode("TIPO");
      sessions.save(session);
    }
    List<EvidenciaStorage.StoredFile> stored = new ArrayList<>();
    for (MultipartFile f : files) stored.add(evidenciaStorage.store(f, rid));
    BotReply reply = bot.onEvidenceUploaded(phone, stored);
    return ResponseEntity.ok(reply);
  }
}