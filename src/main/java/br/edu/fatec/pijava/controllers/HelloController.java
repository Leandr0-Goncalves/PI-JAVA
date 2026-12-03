package br.edu.fatec.pijava.controllers;

import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
public class HelloController {
  @GetMapping("/hello")
  public String hello() {
    return "Hello, World!";
  }

  @GetMapping("/api/health")
  public Map<String, String> health() {
    return Map.of("status", "ok", "backend", "Java / Spring Boot");
  }
}
