package com.fourbyteworks.botsos.api;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity @Table(name="api_client")
public class ApiClient {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  private String name;
  @Column(name="api_key", unique=true) private String apiKey;
  @Column(name="hmac_secret") private String hmacSecret;
  @Column(name="allow_ips") private String allowIps; // CSV/CIDR
  @Column(name="is_active") private boolean isActive = true;
  public Long getId() {
	return id;
  }
  public void setId(Long id) {
	this.id = id;
  }
  public String getName() {
	return name;
  }
  public void setName(String name) {
	this.name = name;
  }
  public String getApiKey() {
	return apiKey;
  }
  public void setApiKey(String apiKey) {
	this.apiKey = apiKey;
  }
  public String getHmacSecret() {
	return hmacSecret;
  }
  public void setHmacSecret(String hmacSecret) {
	this.hmacSecret = hmacSecret;
  }
  public String getAllowIps() {
	return allowIps;
  }
  public void setAllowIps(String allowIps) {
	this.allowIps = allowIps;
  }
  public boolean isActive() {
	return isActive;
  }
  public void setActive(boolean isActive) {
	this.isActive = isActive;
  }
  
  
  
}
