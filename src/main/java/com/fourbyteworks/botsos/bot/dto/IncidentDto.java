package com.fourbyteworks.botsos.bot.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record IncidentDto(
		  String version,
		  String tenant,
		  String incident_id,
		  String type,
		  Instant reported_at,
		  Reporter reporter,
		  Location location,
		  String description,
		  Map<String,Object> metadata,
		  List<Attachment> attachments
		) {
		  public record Reporter(String full_name, String phone_e164) {}
		  public record Location(Double lat, Double lng, String address, String district) {}
		  public record Attachment(String id, String url, String mime, String sha256, Long size_bytes) {}
		}

