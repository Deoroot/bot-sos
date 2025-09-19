package com.fourbyteworks.botsos.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fourbyteworks.botsos.bot.dto.IncidentDto;
import com.fourbyteworks.botsos.bot.dto.PageResponse;
import com.fourbyteworks.botsos.service.IncidentQueryService;

@RestController
@RequestMapping("/api/incidents")

public class IncidentsController {
  private final IncidentQueryService service;
  
  public IncidentsController(IncidentQueryService service) {
	super();
	this.service = service;
}

  @GetMapping
  public PageResponse<IncidentDto> list(
     @RequestParam(value="since", required=false) String since,
     @RequestParam(value="limit", required=false) Integer limit,
     @RequestParam(value="cursor", required=false) String cursor
  ){
    return service.list(since, limit, cursor);
  }
}
