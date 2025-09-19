package com.fourbyteworks.botsos.web;

import com.fourbyteworks.botsos.bot.dto.IncidentV2Dto;
import com.fourbyteworks.botsos.bot.dto.PageResponse;
import com.fourbyteworks.botsos.service.IncidentQueryServiceV2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/incidents")
public class IncidentsControllerV2 {

  private final IncidentQueryServiceV2 service;

  @Autowired
  public IncidentsControllerV2(IncidentQueryServiceV2 service) {
    this.service = service;
  }

  @GetMapping("/v2")
  public PageResponse<IncidentV2Dto> listV2(
      @RequestParam(value = "since", required = false) String since,
      @RequestParam(value = "limit", required = false) Integer limit,
      @RequestParam(value = "cursor", required = false) String cursor
  ) {
    return service.listV2(since, limit, cursor);
  }
}