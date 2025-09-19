package com.fourbyteworks.botsos.api;

import java.nio.charset.StandardCharsets;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class HmacSigner {
	  public static String sign(String secret, String message) {
	    try {
	      Mac mac = Mac.getInstance("HmacSHA256");
	      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
	      byte[] raw = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
	      StringBuilder sb = new StringBuilder(raw.length*2);
	      for (byte b: raw) sb.append(String.format("%02x", b));
	      return sb.toString();
	    } catch(Exception e){ throw new RuntimeException(e); }
	  }
	}

