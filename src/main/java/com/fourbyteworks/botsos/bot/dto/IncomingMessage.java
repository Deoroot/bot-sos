package com.fourbyteworks.botsos.bot.dto;

import java.util.List;

public record IncomingMessage(
    String phone,           // +51...
    String text,            // texto libre o botón
    Double lat,             // opcional
    Double lng,             // opcional
    String googleMapsUrl,   // opcional
    List<String> mediaUrls, // opcional (imágenes/videos)
    String mediaBase64      // opcional (si viene de app propia)
) {
  /* ======= CONSTRUCTORES DE CONVENIENCIA ======= */
  public IncomingMessage(String phone, String text) {
    this(phone, text, null, null, null, null, null);
  }
  public IncomingMessage(String phone, String text, Double lat, Double lng) {
    this(phone, text, lat, lng, null, null, null);
  }

  /* ======= FACTORÍAS ESTÁTICAS (RECOMENDADO USAR ESTAS) ======= */
  public static IncomingMessage text(String phone, String body) {
    return new IncomingMessage(phone, body, null, null, null, null, null);
  }
  public static IncomingMessage location(String phone, Double lat, Double lng) {
    // si quieres, aquí puedes generar el enlace de Google Maps
    String gmaps = (lat != null && lng != null)
        ? ("https://maps.google.com/?q=" + lat + "," + lng)
        : null;
    return new IncomingMessage(phone, null, lat, lng, gmaps, null, null);
  }
  public static IncomingMessage mediaUrls(String phone, List<String> urls) {
    return new IncomingMessage(phone, null, null, null, null, urls, null);
  }
  public static IncomingMessage mediaBase64(String phone, String base64) {
    return new IncomingMessage(phone, null, null, null, null, null, base64);
  }
}