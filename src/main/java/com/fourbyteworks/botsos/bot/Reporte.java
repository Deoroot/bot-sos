package com.fourbyteworks.botsos.bot;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

import com.fourbyteworks.botsos.bot.dto.TipoEmergencia;

@Entity
@Table(name = "reporte")
public class Reporte {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo", length = 50)  // la columna es VARCHAR en la BD
  private TipoEmergencia tipo;

  @Column(name = "descripcion", length = 1000)
  private String descripcion;

  @Column(name = "distrito", length = 200)
  private String distrito;

  @Column(name = "direccion", length = 500)
  private String direccion;

  @Column(name = "lat")
  private Double lat;

  @Column(name = "lng")
  private Double lng;

  @Column(name = "telefono", length = 50)
  private String telefono;

  @Column(name = "estado", length = 50)
  private String estado; // BORRADOR | REGISTRADO | ...

  @Column(name = "created_at")
  private OffsetDateTime createdAt = OffsetDateTime.now();

  @Column(name = "updated_at")
  private OffsetDateTime updatedAt = OffsetDateTime.now();

  @PrePersist
  void onInsert() {
    var now = OffsetDateTime.now();
    if (createdAt == null) createdAt = now;
    updatedAt = now;
  }

  @PreUpdate
  void onUpdate() {
    updatedAt = OffsetDateTime.now();
  }

  // getters/setters
  public Long getId() { return id; }

  public TipoEmergencia getTipo() { return tipo; }
  public void setTipo(TipoEmergencia tipo) { this.tipo = tipo; }

  public String getDescripcion() { return descripcion; }
  public void setDescripcion(String d) { this.descripcion = d; }

  public String getDistrito() { return distrito; }
  public void setDistrito(String d) { this.distrito = d; }

  public String getDireccion() { return direccion; }
  public void setDireccion(String d) { this.direccion = d; }

  public Double getLat() { return lat; }
  public void setLat(Double lat) { this.lat = lat; }

  public Double getLng() { return lng; }
  public void setLng(Double lng) { this.lng = lng; }

  public String getTelefono() { return telefono; }
  public void setTelefono(String t) { this.telefono = t; }

  public String getEstado() { return estado; }
  public void setEstado(String e) { this.estado = e; }

  public OffsetDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

  public OffsetDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
