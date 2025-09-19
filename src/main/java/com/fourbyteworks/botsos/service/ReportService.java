package com.fourbyteworks.botsos.service;

import com.fourbyteworks.botsos.bot.Reportante;
import com.fourbyteworks.botsos.bot.Reporte;
import com.fourbyteworks.botsos.bot.dto.TipoEmergencia;
import com.fourbyteworks.botsos.domain.ReportanteRepository;
import com.fourbyteworks.botsos.domain.ReporteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;

@Service
public class ReportService {

  private final ReporteRepository reporteRepo;
  private final ReportanteRepository reportanteRepo;

  public ReportService(ReporteRepository rr, ReportanteRepository rpr){
    this.reporteRepo = rr;
    this.reportanteRepo = rpr;
  }

  @Transactional
  public Long crearBorrador(String telefono){
    Reporte r = new Reporte();
    r.setTelefono(telefono);
    r.setEstado("BORRADOR");
    // si tienes timestamps:
    trySetCreatedUpdated(r);
    reporteRepo.save(r);
    return r.getId();
  }

  @Transactional
  public void setTipo(Long reporteId, TipoEmergencia tipo){
    Reporte r = reporteRepo.findById(reporteId).orElseThrow();
    if (tipo != null) {
      // Variante A (tipo es enum en Reporte):
      r.setTipo(tipo);

      // Variante B (si Reporte.tipo es String):
      // r.setTipo(tipo.name());
    } else {
      // Variante A:
      r.setTipo(null);

      // Variante B:
      // r.setTipo(null);
    }
    trySetUpdated(r);
    // no hace falta save explícito si usas JPA + @Transactional (dirty checking),
    // pero no hace daño:
    reporteRepo.save(r);
  }

  @Transactional
  public void setReportante(Long reporteId, String nombre){
    Reporte r = reporteRepo.findById(reporteId).orElseThrow();
    Reportante p = new Reportante();
    p.setReporte(r);
    p.setNombreCompleto(nombre);
    reportanteRepo.save(p);
    trySetUpdated(r);
    reporteRepo.save(r);
  }

  @Transactional
  public void setUbicacion(Long reporteId, String distrito, String direccion, Double lat, Double lng){
    Reporte r = reporteRepo.findById(reporteId).orElseThrow();
    // no sobreescribas con null
    if (distrito != null)  r.setDistrito(distrito);
    if (direccion != null) r.setDireccion(direccion);
    if (lat != null)       r.setLat(lat);
    if (lng != null)       r.setLng(lng);
    trySetUpdated(r);
    reporteRepo.save(r);
  }

  @Transactional
  public void confirmar(Long reporteId){
    Reporte r = reporteRepo.findById(reporteId).orElseThrow();
    r.setEstado("REGISTRADO");
    trySetUpdated(r);
    reporteRepo.save(r);
  }

  // ✅ Esta es la firma que espera BotService
  @Transactional(readOnly = true)
  public Optional<Reporte> findById(Long reporteId) {
    return reporteRepo.findById(reporteId);
  }

  /* Helpers opcionales para timestamps si existen en tu entidad */
  private void trySetCreatedUpdated(Reporte r) {
    try {
      var now = OffsetDateTime.now();
      // si tu entidad tiene estos setters:
      r.setCreatedAt(now);
      r.setUpdatedAt(now);
    } catch (Throwable ignore) { }
  }

  private void trySetUpdated(Reporte r) {
    try {
      r.setUpdatedAt(OffsetDateTime.now());
    } catch (Throwable ignore) { }
  }
}
