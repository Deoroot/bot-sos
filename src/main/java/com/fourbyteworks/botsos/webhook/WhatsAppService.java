package com.fourbyteworks.botsos.webhook;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fourbyteworks.botsos.config.WhatsAppProps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Service
public class WhatsAppService {

  private static final Logger log = LoggerFactory.getLogger(WhatsAppService.class);

  private final WhatsAppProps props;
  private final RestTemplate http = new RestTemplate();
  private final ObjectMapper om = new ObjectMapper();

  public WhatsAppService(WhatsAppProps props){
    this.props = props;
  }

  public void sendText(String toE164, String body) {
    String to = normalizeTo(toE164);
    String url = props.getGraphBase() + "/" + props.getPhoneNumberId() + "/messages";

    var payload = om.createObjectNode()
        .put("messaging_product", "whatsapp")
        .put("recipient_type", "individual")
        .put("to", to)
        .put("type", "text");
    payload.set("text", om.createObjectNode()
        .put("preview_url", false)
        .put("body", body));

    var headers = new HttpHeaders();
    headers.setBearerAuth(props.getAccessToken());
    headers.setContentType(MediaType.APPLICATION_JSON);

    try {
      ResponseEntity<String> resp =
          http.postForEntity(url, new HttpEntity<>(payload.toString(), headers), String.class);

      log.info("[WA TX] to={} phoneNumberId={} status={} resp={}",
          to, props.getPhoneNumberId(), resp.getStatusCodeValue(),
          truncate(resp.getBody(), 800));
    } catch (HttpStatusCodeException e) {
      // Muestra status y body de error de Graph (muy útil p/diagnóstico)
      log.error("[WA TX][HTTP {}] to={} phoneNumberId={} errorBody={}",
          e.getStatusCode().value(), to, props.getPhoneNumberId(), truncate(e.getResponseBodyAsString(), 1200));
      throw e;
    } catch (Exception e) {
      log.error("[WA TX][ERROR] to={} phoneNumberId={} msg={}", to, props.getPhoneNumberId(), e.toString(), e);
      throw e;
    }
  }

  /** 1) Obtener URL firmada de un media_id */
  public String getMediaUrl(String mediaId) throws Exception {
    String url = props.getGraphBase() + "/" + mediaId;
    var headers = new HttpHeaders();
    headers.setBearerAuth(props.getAccessToken());

    try {
      var resp = http.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
      JsonNode json = om.readTree(resp.getBody());
      String signed = json.path("url").asText();
      log.debug("[WA MEDIA URL] id={} status={} url={}", mediaId, resp.getStatusCodeValue(), signed);
      return signed;
    } catch (HttpStatusCodeException e) {
      log.error("[WA MEDIA URL][HTTP {}] id={} body={}", e.getStatusCode().value(), mediaId, truncate(e.getResponseBodyAsString(), 800));
      throw e;
    }
  }

  /** 2) Descargar bytes desde la URL firmada */
  public byte[] downloadFromUrl(String signedUrl) {
    var headers = new HttpHeaders();
    headers.setBearerAuth(props.getAccessToken()); // requerido por Graph para media

    try {
      var resp = http.exchange(signedUrl, HttpMethod.GET, new HttpEntity<>(headers), byte[].class);
      log.debug("[WA MEDIA DL] status={} bytes={}", resp.getStatusCodeValue(),
          resp.getBody()!=null ? resp.getBody().length : -1);
      return resp.getBody();
    } catch (HttpStatusCodeException e) {
      log.error("[WA MEDIA DL][HTTP {}] body={}", e.getStatusCode().value(), truncate(e.getResponseBodyAsString(), 800));
      throw e;
    }
  }

  private String normalizeTo(String phone){
    if (phone == null) return null;
    // Graph acepta "51XXXXXXXXX" (sin '+'); si viene con '+', lo removemos
    return phone.startsWith("+") ? phone.substring(1) : phone;
  }

  private String truncate(String s, int max){
    if (s == null) return null;
    return s.length() > max ? s.substring(0, max) + "..." : s;
  }
}
