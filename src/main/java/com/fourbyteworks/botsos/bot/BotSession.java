package com.fourbyteworks.botsos.bot;

public class BotSession {
  private final String phone;
  private String menuCode = "SOS";  // menú por defecto
  private String stepCode = null;   // p. ej. "TIPO"
  private Long reporteId;

  // Acumuladores (negocio)
  private String nombreReportante;
  private String direccion;
  private Double lat;
  private Double lng;
  private String tipoEmergencia; // POLICIAL/HOSPITALARIO/INCENDIO (texto mapeado desde opción)
  private int evidenciasCount = 0;
  private int evidenciasMax = 2;

  public BotSession(String phone) { this.phone = phone; }

  public String getPhone() { return phone; }
  public String getMenuCode() { return menuCode; }
  public void setMenuCode(String menuCode) { this.menuCode = menuCode; }
  public String getStepCode() { return stepCode; }
  public void setStepCode(String stepCode) { this.stepCode = stepCode; }
  public Long getReporteId() { return reporteId; }
  public void setReporteId(Long reporteId) { this.reporteId = reporteId; }

  public String getNombreReportante() { return nombreReportante; }
  public void setNombreReportante(String nombreReportante) { this.nombreReportante = nombreReportante; }
  public String getDireccion() { return direccion; }
  public void setDireccion(String direccion) { this.direccion = direccion; }
  public Double getLat() { return lat; }
  public void setLat(Double lat) { this.lat = lat; }
  public Double getLng() { return lng; }
  public void setLng(Double lng) { this.lng = lng; }
  public String getTipoEmergencia() { return tipoEmergencia; }
  public void setTipoEmergencia(String tipoEmergencia) { this.tipoEmergencia = tipoEmergencia; }
  public int getEvidenciasCount() { return evidenciasCount; }
  public void incEvidencias(int n){ this.evidenciasCount += n; }
  public int getEvidenciasMax() { return evidenciasMax; }
  public void setEvidenciasMax(int max){ this.evidenciasMax = max; }
}