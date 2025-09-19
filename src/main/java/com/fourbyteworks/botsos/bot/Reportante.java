package com.fourbyteworks.botsos.bot;

import jakarta.persistence.*;

@Entity
public class Reportante {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private Reporte reporte;

  private String nombreCompleto;

  // getters/setters
  public Long getId(){ return id; }
  public Reporte getReporte(){ return reporte; }
  public void setReporte(Reporte r){ this.reporte = r; }
  public String getNombreCompleto(){ return nombreCompleto; }
  public void setNombreCompleto(String n){ this.nombreCompleto = n; }
}
