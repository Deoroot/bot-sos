package com.fourbyteworks.botsos.service;

import com.fourbyteworks.botsos.bot.dto.IncidentV2Dto;
import com.fourbyteworks.botsos.bot.dto.PageResponse;
import com.fourbyteworks.botsos.domain.EvidenciaRepository;
import com.fourbyteworks.botsos.domain.ReportanteRepository;
import com.fourbyteworks.botsos.domain.ReporteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class IncidentQueryServiceV2 {

  private final ReporteRepository reporteRepo;
  private final ReportanteRepository reportanteRepo;
  private final EvidenciaRepository evidenciaRepo;

  @Value("${app.page.default-limit:200}")
  int defaultLimit;

  private static final ZoneId LIMA = ZoneId.of("America/Lima");
  private static final DateTimeFormatter FECHA_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  @Autowired
  public IncidentQueryServiceV2(ReporteRepository reporteRepo,
                                ReportanteRepository reportanteRepo,
                                EvidenciaRepository evidenciaRepo) {
    this.reporteRepo = reporteRepo;
    this.reportanteRepo = reportanteRepo;
    this.evidenciaRepo = evidenciaRepo;
  }

  public PageResponse<IncidentV2Dto> listV2(String sinceIso, Integer limit, String cursor) {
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

	  // 👇 pedimos una fila extra
	  var page = reporteRepo.pageAfter(ts, idAfter, PageRequest.of(0, pageSize + 1));
	  var rows = page.getContent();

	  boolean hasNext = rows.size() > pageSize;
	  if (hasNext) {
	    // recortamos a pageSize
	    rows = rows.subList(0, pageSize);
	  }

	  var items = rows.stream().map(r -> {
	    var rep = reportanteRepo.findFirstByReporteId(r.getId()).orElse(null);

	    String codigo = String.format("E-%03d", r.getId());
	    OffsetDateTime created = Optional.ofNullable(r.getCreatedAt())
	        .orElse(OffsetDateTime.now(ZoneOffset.UTC));
	    String fecha = created.atZoneSameInstant(LIMA).format(FECHA_FMT);

	    var evidencia = evidenciaRepo.findByReporte_Id(r.getId()).stream()
	        .map(e -> new IncidentV2Dto.Evidencia(
	            String.valueOf(e.getId()), e.getUrlArchivo(), e.getContentType(),
	            e.getSha256(), e.getSizeBytes()))
	        .toList();

	    var dataReportante = new IncidentV2Dto.DataReportante(
	        rep != null ? rep.getNombreCompleto() : null,
	        new IncidentV2Dto.Metadata(r.getTelefono(), fecha,
	            new IncidentV2Dto.Location(r.getLat(), r.getLng()))
	    );

	    return new IncidentV2Dto(
	        String.valueOf(r.getId()), codigo,
	        r.getTipo() != null ? r.getTipo().toString() : null,
	        dataReportante, r.getDescripcion(), r.getDireccion(), evidencia
	    );
	  }).toList();

	  String next = null;
	  if (hasNext && !rows.isEmpty()) {
	    var last = rows.get(rows.size() - 1);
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