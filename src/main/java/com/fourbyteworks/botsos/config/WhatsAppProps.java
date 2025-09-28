package com.fourbyteworks.botsos.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.whatsapp")
public class WhatsAppProps {
  private String verifyToken;
  private String appSecret;
  private String accessToken;
  private String phoneNumberId;
  private String graphBase;

  // getters/setters...
  public String getVerifyToken(){ return verifyToken; }
  public void setVerifyToken(String v){ this.verifyToken = v; }
  public String getAppSecret(){ return appSecret; }
  public void setAppSecret(String s){ this.appSecret = s; }
  public String getAccessToken(){ return accessToken; }
  public void setAccessToken(String t){ this.accessToken = t; }
  public String getPhoneNumberId(){ return phoneNumberId; }
  public void setPhoneNumberId(String p){ this.phoneNumberId = p; }
  public String getGraphBase(){ return graphBase; }
  public void setGraphBase(String g){ this.graphBase = g; }

  public String masked(String s){
    if (s == null || s.length() < 8) return "****";
    return s.substring(0,4) + "****" + s.substring(s.length()-4);
  }

  @jakarta.annotation.PostConstruct
  public void logOnStart() {
    System.out.println("[WA] phoneNumberId=" + phoneNumberId
        + " graphBase=" + graphBase
        + " verifyToken=" + masked(verifyToken)
        + " appSecret=" + masked(appSecret)
        + " accessToken=" + masked(accessToken));
  }
}