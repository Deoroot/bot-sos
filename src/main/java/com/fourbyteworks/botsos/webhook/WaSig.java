package com.fourbyteworks.botsos.webhook;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

final class WaSig {
  static boolean verify(String appSecret, String rawBody, String header) {
    if (header == null || !header.startsWith("sha256=")) return false;
    String hex = header.substring("sha256=".length());
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      byte[] h = mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder(h.length*2);
      for (byte b : h) sb.append(String.format("%02x", b));
      return sb.toString().equalsIgnoreCase(hex);
    } catch (Exception e) { return false; }
  }
}