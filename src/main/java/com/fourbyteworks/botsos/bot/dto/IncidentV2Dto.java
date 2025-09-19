package com.fourbyteworks.botsos.bot.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record IncidentV2Dto(
    @JsonProperty("incident_id") String incidentId,
    @JsonProperty("codigo") String codigo,
    @JsonProperty("type") String type,
    @JsonProperty("data_reportante") DataReportante dataReportante,
    @JsonProperty("description") String description,
    @JsonProperty("dirección_reporte") String direccionReporte,
    @JsonProperty("evidencia") List<Evidencia> evidencia
) {
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record DataReportante(
      @JsonProperty("name") String name,
      @JsonProperty("metadata") Metadata metadata
  ) {}

  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record Metadata(
      @JsonProperty("phone") String phone,
      @JsonProperty("fecha") String fecha,
      @JsonProperty("location") Location location
  ) {}

  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record Location(
      @JsonProperty("lat") Double lat,
      @JsonProperty("lng") Double lng
  ) {}

  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record Evidencia(
      @JsonProperty("id") String id,
      @JsonProperty("url") String url,
      @JsonProperty("mime") String mime,
      @JsonProperty("sha256") String sha256,
      @JsonProperty("size_bytes") Long sizeBytes
  ) {}
}