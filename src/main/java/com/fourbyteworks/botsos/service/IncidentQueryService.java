package com.fourbyteworks.botsos.service;

import com.fourbyteworks.botsos.bot.dto.IncidentDto;
import com.fourbyteworks.botsos.bot.dto.PageResponse;
import com.fourbyteworks.botsos.domain.EvidenciaRepository;
import com.fourbyteworks.botsos.domain.ReportanteRepository;
import com.fourbyteworks.botsos.domain.ReporteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class IncidentQueryService {

  private final ReporteRepository reporteRepo;
  private final ReportanteRepository reportanteRepo;
  private final EvidenciaRepository evidenciaRepo;

  @Value("${app.page.default-limit:200}")
  int defaultLimit;

  @Autowired
  public IncidentQueryService(ReporteRepository reporteRepo,
                              ReportanteRepository reportanteRepo,
                              EvidenciaRepository evidenciaRepo) {
    this.reporteRepo = reporteRepo;
    this.reportanteRepo = reportanteRepo;
    this.evidenciaRepo = evidenciaRepo;
  }

  public PageResponse<IncidentDto> list(String sinceIso, Integer limit, String cursor) {
    int pageSize = (limit == null || limit <= 0 || limit > 500) ? defaultLimit : limit;

    OffsetDateTime ts = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
    long idAfter = 0L;

    if (cursor != null && !cursor.isBlank()) {
      var raw = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
      var parts = raw.split("\\|", 2);
      ts = parseOdt(parts[0]);
      idAfter = Long.parseLong(parts[1]);
    } else if (sinceIso != null && !sinceIso.isBlank()) {
      ts = parseOdt(sinceIso);
    }

    var page = reporteRepo.pageAfter(ts, idAfter, PageRequest.of(0, pageSize));

    var items = page.getContent().stream().map(r -> {
      var rep = reportanteRepo.findFirstByReporteId(r.getId()).orElse(null);
      var atts = evidenciaRepo.findByReporte_Id(r.getId()).stream()
          .map(e -> new IncidentDto.Attachment(
              String.valueOf(e.getId()), e.getUrlArchivo(), e.getContentType(), null, null))
          .toList();

      Instant reportedAt = Optional.ofNullable(r.getCreatedAt())
          .map(OffsetDateTime::toInstant)
          .orElseGet(Instant::now);

      String typeStr = (r.getTipo() == null) ? null : r.getTipo().toString();
      Map<String,Object> metadata = new HashMap<>();
      metadata.put("estado", r.getEstado());

      return new IncidentDto(
          "1.0", "botsos", "rep_" + r.getId(),
          typeStr, reportedAt,
          new IncidentDto.Reporter(rep != null ? rep.getNombreCompleto() : null, r.getTelefono()),
          new IncidentDto.Location(r.getLat(), r.getLng(), r.getDireccion(), r.getDistrito()),
          r.getDescripcion(),
          metadata, atts
      );
    }).toList();

    String next = null;
    if (!page.getContent().isEmpty()) {
      var last = page.getContent().get(page.getContent().size() - 1);
      var token = last.getCreatedAt().toString() + "|" + last.getId();
      next = Base64.getUrlEncoder().withoutPadding()
          .encodeToString(token.getBytes(StandardCharsets.UTF_8));
    }

    return new PageResponse<>(items, next);
  }

  private OffsetDateTime parseOdt(String iso) {
    try { return OffsetDateTime.parse(iso); }
    catch (Exception ignore) {
      Instant i = Instant.parse(iso);
      return OffsetDateTime.ofInstant(i, ZoneOffset.UTC);
    }
  }
}
