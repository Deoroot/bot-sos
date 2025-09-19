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
) {}