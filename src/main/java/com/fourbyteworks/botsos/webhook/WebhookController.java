package com.fourbyteworks.botsos.webhook;

import com.fourbyteworks.botsos.bot.BotService;
import com.fourbyteworks.botsos.bot.SessionStore;
import com.fourbyteworks.botsos.bot.dto.BotReply;
import com.fourbyteworks.botsos.bot.dto.IncomingMessage;
import com.fourbyteworks.botsos.domain.EvidenciaStorage;
import com.fourbyteworks.botsos.service.ReportService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/webhook")
public class WebhookController {

  private final BotService bot;
  private final EvidenciaStorage evidenciaStorage;
  private final SessionStore sessions;
  private final ReportService reportService;

  // Inyección por constructor
  public WebhookController(BotService bot,
                           EvidenciaStorage evidenciaStorage,
                           SessionStore sessions,
                           ReportService reportService) {
    this.bot = bot;
    this.evidenciaStorage = evidenciaStorage;
    this.sessions = sessions;
    this.reportService = reportService;
  }

  // Verificación (stub)
  @GetMapping("/whatsapp")
  public ResponseEntity<String> verify(@RequestParam(name="hub.mode", required=false) String mode,
                                       @RequestParam(name="hub.challenge", required=false) String challenge,
                                       @RequestParam(name="hub.verify_token", required=false) String token) {
    return (bot.verifyToken(token)) ? ResponseEntity.ok(challenge != null ? challenge : "") : ResponseEntity.status(403).build();
  }

  // Entrada real (stub)
  @PostMapping("/whatsapp")
  public ResponseEntity<Void> receive(@RequestBody Map<String,Object> update) {
    return ResponseEntity.ok().build();
  }

  // Simulador texto
  @PostMapping("/test")
  public ResponseEntity<BotReply> simulate(@RequestBody IncomingMessage msg) {
    return ResponseEntity.ok(bot.onSimulated(msg));
  }

  // ✅ Simulador media DURANTE el flujo
  @PostMapping(value = "/test-media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<BotReply> simulateMedia(@RequestParam("phone") String phone,
                                                @RequestParam("files") MultipartFile[] files) throws Exception {

    // Asegurar borrador + sesión
    var session = sessions.getOrCreate(phone);
    Long rid = session.getReporteId();
    if (rid == null) {
      rid = reportService.crearBorrador(phone);
      session.setReporteId(rid);
      if (session.getStepCode() == null) session.setStepCode("TIPO");
      sessions.save(session);
    }

    // Guardar archivos y delegar al bot
    List<EvidenciaStorage.StoredFile> stored = new ArrayList<>();
    for (MultipartFile f : files) {
      stored.add(evidenciaStorage.store(f, rid));
    }
    var reply = bot.onEvidenceUploaded(phone, stored);
    return ResponseEntity.ok(reply);
  }
}
