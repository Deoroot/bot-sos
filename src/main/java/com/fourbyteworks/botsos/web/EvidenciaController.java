package com.fourbyteworks.botsos.web;

import com.fourbyteworks.botsos.bot.Evidencia;
import com.fourbyteworks.botsos.bot.Reporte;
import com.fourbyteworks.botsos.domain.EvidenciaRepository;
import com.fourbyteworks.botsos.domain.EvidenciaStorage;
import com.fourbyteworks.botsos.domain.ReporteRepository;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/reportes")
public class EvidenciaController {

  private final ReporteRepository reporteRepo;
  private final EvidenciaRepository evidenciaRepo;
  private final EvidenciaStorage storage;

  public EvidenciaController(ReporteRepository r, EvidenciaRepository e, EvidenciaStorage s) {
    this.reporteRepo = r; this.evidenciaRepo = e; this.storage = s;
  }

  @PostMapping(value = "/{id}/evidencias", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @Transactional
  public ResponseEntity<?> upload(@PathVariable Long id, @RequestParam("files") MultipartFile[] files) {
    try {
      Optional<Reporte> or = reporteRepo.findById(id);
      if (or.isEmpty()) return ResponseEntity.notFound().build();
      Reporte rep = or.get();

      List<Map<String, Object>> saved = new ArrayList<>();
      for (MultipartFile file : files) {
        var stored = storage.store(file, id);

        Evidencia ev = new Evidencia();
        ev.setReporte(rep);
        ev.setTipo(guessType(stored.contentType()));
        ev.setContentType(stored.contentType());
        ev.setUrlArchivo(stored.publicUrl());   // <- antes: relativeUrl()
        ev.setFuente("SIMULADOR");

        // Si tu entidad Evidencia ya tiene estos campos, puedes descomentar:
        // ev.setSizeBytes(stored.sizeBytes());
        // ev.setSha256(stored.sha256());

        evidenciaRepo.save(ev);

        saved.add(Map.of(
          "url", stored.publicUrl(),            // <- antes: relativeUrl()
          "contentType", stored.contentType(),
          "size", stored.sizeBytes()            // <- antes: size()
        ));
      }
      return ResponseEntity.ok(Map.of("reporteId", id, "evidencias", saved));
    } catch (Exception ex) {
      ex.printStackTrace();
      return ResponseEntity.internalServerError()
        .body(Map.of("error", ex.getClass().getSimpleName(), "message", ex.getMessage()));
    }
  }

  private String guessType(String ct) {
    if (ct == null) return "FILE";
    if (ct.startsWith("image/")) return "IMAGE";
    if (ct.startsWith("video/")) return "VIDEO";
    if (ct.startsWith("audio/")) return "AUDIO";
    return "FILE";
  }
}