package com.fourbyteworks.botsos.api;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fourbyteworks.botsos.domain.ApiAccessLogRepo;
import com.fourbyteworks.botsos.domain.ApiClientRepo;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class ApiAuthService {
  private final ApiClientRepo clients;
  private final ApiAccessLogRepo logs;

	public ApiAuthService(ApiClientRepo clients,ApiAccessLogRepo logs) {
		  this.clients = clients;
		  this.logs = logs;
		}	
  
  @Value("${app.security.clock-skew-seconds:120}") long skew;

  public ApiClient authenticate(HttpServletRequest req, String apiKey, String ts, String sig, String body) {
    var client = clients.findByApiKeyAndIsActiveTrue(apiKey)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "api key inválida"));

    // validar IP si corresponde
    String ip = clientIp(req);
    if (client.getAllowIps()!=null && !client.getAllowIps().isBlank()) {
      if (!Arrays.stream(client.getAllowIps().split(","))
                 .map(String::trim).anyMatch(allow -> allow.equals(ip)))
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "IP no permitida");
    }

    // validar timestamp
    Instant t;
    try { t = Instant.parse(ts); } catch(Exception ex){ throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"timestamp inválido"); }
    if (Math.abs(Duration.between(Instant.now(), t).getSeconds()) > skew)
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "timestamp fuera de ventana");

    // firmar
    String method = req.getMethod();
    String path   = req.getRequestURI();
    String query  = Optional.ofNullable(req.getQueryString()).orElse("");
    String toSign = method + "\n" + path + "\n" + query + "\n" + ts + "\n" + body;
    String expected = HmacSigner.sign(client.getHmacSecret(), toSign);
    if (!expected.equalsIgnoreCase(sig))
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"firma inválida");
    return client;
  }

  public void audit(ApiClient c, HttpServletRequest req, int status, int latencyMs) {
    var log = new ApiAccessLog();
    log.setClient(c);
    log.setMethod(req.getMethod());
    log.setPath(req.getRequestURI());
    log.setQuery(Optional.ofNullable(req.getQueryString()).orElse(""));
    log.setStatus(status);
    log.setLatencyMs(latencyMs);
    log.setRemoteIp(clientIp(req));
    logs.save(log);
  }

  private String clientIp(HttpServletRequest req) {
    String xff = req.getHeader("X-Forwarded-For");
    if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
    return Optional.ofNullable(req.getRemoteAddr()).orElse("unknown");
  }
}
