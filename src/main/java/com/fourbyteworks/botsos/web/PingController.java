package com.fourbyteworks.botsos.web;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PingController {
  @GetMapping("/_echo")
  public String echo(){ return "ok"; }
}
