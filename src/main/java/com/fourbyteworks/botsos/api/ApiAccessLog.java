package com.fourbyteworks.botsos.api;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity @Table(name="api_access_log")
public class ApiAccessLog {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @ManyToOne @JoinColumn(name="client_id") private ApiClient client;
  private Instant ts = Instant.now();
  private String method;  private String path;  private String query;
  private Integer status; private Integer latencyMs; private String remoteIp;

  public Long getId() {
	return id;
  }
  public void setId(Long id) {
	this.id = id;
  }
  public ApiClient getClient() {
	return client;
  }
  public void setClient(ApiClient client) {
	this.client = client;
  }
  public Instant getTs() {
	return ts;
  }
  public void setTs(Instant ts) {
	this.ts = ts;
  }
  public String getMethod() {
	return method;
  }
  public void setMethod(String method) {
	this.method = method;
  }
  public String getPath() {
	return path;
  }
  public void setPath(String path) {
	this.path = path;
  }
  public String getQuery() {
	return query;
  }
  public void setQuery(String query) {
	this.query = query;
  }
  public Integer getStatus() {
	return status;
  }
  public void setStatus(Integer status) {
	this.status = status;
  }
  public Integer getLatencyMs() {
	return latencyMs;
  }
  public void setLatencyMs(Integer latencyMs) {
	this.latencyMs = latencyMs;
  }
  public String getRemoteIp() {
	return remoteIp;
  }
  public void setRemoteIp(String remoteIp) {
	this.remoteIp = remoteIp;
  }
}