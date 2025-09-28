package com.fourbyteworks.botsos.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class HmacAuthFilter extends OncePerRequestFilter {

  private final ApiAuthService auth;
  private final ObjectMapper om = new ObjectMapper();
  
  public HmacAuthFilter(ApiAuthService auth) {
	super();
	this.auth = auth;
}

  @Override
  protected boolean shouldNotFilter(HttpServletRequest req){
    String p = req.getRequestURI();
    return p.startsWith("/h2")
        || p.startsWith("/actuator/health")
        || p.equals("/webhook/whatsapp");   // <- Meta no manda tus headers HMAC
  }

  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws IOException, ServletException {

    long t0 = System.currentTimeMillis();

    String apiKey = req.getHeader("X-Api-Key");
    String ts     = req.getHeader("X-Timestamp");
    String sig    = req.getHeader("X-Signature");
    if (apiKey == null || ts == null || sig == null) {
      res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Faltan cabeceras");
      return;
    }

    String contentType = Optional.ofNullable(req.getContentType()).orElse("").toLowerCase();
    boolean isMultipart = contentType.startsWith("multipart/");
    boolean isJson      = contentType.startsWith("application/json");

    ApiClient client;

    if (isMultipart) {
      // ⚠️ NO envuelvas ni leas el body: firma con body vacío
      try {
        client = auth.authenticate(req, apiKey, ts, sig, "");
      } catch (ResponseStatusException ex) {
        res.sendError(ex.getStatusCode().value(), ex.getReason());
        return;
      }
      
      /* >>> AÑADIR ESTO <<< */
      var authToken = new UsernamePasswordAuthenticationToken(
          client.getName(),  // principal (o client.getId())
          null,
          List.of(new SimpleGrantedAuthority("ROLE_API"))
      );
      SecurityContextHolder.getContext().setAuthentication(authToken);
      /* >>> FIN AÑADIDO <<< */

      StatusCaptureResponse wrapper = new StatusCaptureResponse(res);
      chain.doFilter(req, wrapper); // pasa el request original
      auth.audit(client, req, wrapper.getStatus(), (int)(System.currentTimeMillis()-t0));
      return;
    }

    // Para JSON u otros: envuelve y canoniza body
    CachedBodyHttpServletRequest wrapped = new CachedBodyHttpServletRequest(req);

    String rawBody = "";
    if (!HttpMethod.GET.matches(wrapped.getMethod()) && !HttpMethod.DELETE.matches(wrapped.getMethod())) {
      rawBody = wrapped.getCachedBodyAsString();
    }

    String bodyForSign = rawBody;
    if (isJson && !rawBody.isBlank()) {
      try {
        Object tree = om.readTree(rawBody);
        bodyForSign = om.writeValueAsString(tree); // minificar/canonizar
      } catch (Exception ignore) {}
    }

    try {
      client = auth.authenticate(wrapped, apiKey, ts, sig, bodyForSign);
    } catch (ResponseStatusException ex) {
      res.sendError(ex.getStatusCode().value(), ex.getReason());
      return;
    }
    
    /* >>> AÑADIR ESTO <<< */
    var authToken = new UsernamePasswordAuthenticationToken(
        client.getName(),
        null,
        List.of(new SimpleGrantedAuthority("ROLE_API"))
    );
    SecurityContextHolder.getContext().setAuthentication(authToken);
    /* >>> FIN AÑADIDO <<< */

    StatusCaptureResponse wrapper = new StatusCaptureResponse(res);
    chain.doFilter(wrapped, wrapper);
    auth.audit(client, wrapped, wrapper.getStatus(), (int)(System.currentTimeMillis()-t0));
  }

  // Captura status para auditoría
  static class StatusCaptureResponse extends HttpServletResponseWrapper {
    private int httpStatus = 200;
    StatusCaptureResponse(HttpServletResponse response) { super(response); }
    @Override public void setStatus(int sc){ super.setStatus(sc); this.httpStatus = sc; }
    @Override public void sendError(int sc) throws IOException { this.httpStatus = sc; super.sendError(sc); }
    @Override public void sendError(int sc, String msg) throws IOException { this.httpStatus = sc; super.sendError(sc, msg); }
    public int getStatus(){ return httpStatus; }
  }
}