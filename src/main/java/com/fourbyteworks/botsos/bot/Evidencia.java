package com.fourbyteworks.botsos.bot;

import jakarta.persistence.*;

@Entity
@Table(name = "evidencia")
public class Evidencia {

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reporte_id")   // FK en la tabla evidencia
  private Reporte reporte;

  @Column(name = "tipo")
  private String tipo;               // IMAGE/VIDEO/AUDIO

  @Column(name = "url_archivo")
  private String urlArchivo;         // ruta local o S3

  @Column(name = "content_type")
  private String contentType;        // image/jpeg, etc.

  @Column(name = "fuente")
  private String fuente;             // WHATSAPP/APP

  @Column(name = "sha256")
  private String sha256;             // hex de 64 chars

  @Column(name = "size_bytes")
  private Long sizeBytes;

  // Getters / Setters
  public Long getId() { return id; }

  public Reporte getReporte() { return reporte; }
  public void setReporte(Reporte reporte) { this.reporte = reporte; }

  public String getTipo() { return tipo; }
  public void setTipo(String tipo) { this.tipo = tipo; }

  public String getUrlArchivo() { return urlArchivo; }
  public void setUrlArchivo(String urlArchivo) { this.urlArchivo = urlArchivo; }

  public String getContentType() { return contentType; }
  public void setContentType(String contentType) { this.contentType = contentType; }

  public String getFuente() { return fuente; }
  public void setFuente(String fuente) { this.fuente = fuente; }

  public String getSha256() { return sha256; }
  public void setSha256(String sha256) { this.sha256 = sha256; }

  public Long getSizeBytes() { return sizeBytes; }
  public void setSizeBytes(Long sizeBytes) { this.sizeBytes = sizeBytes; }
}
