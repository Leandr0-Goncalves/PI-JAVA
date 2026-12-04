package br.edu.fatec.pijava.controllers;

import java.util.Map;
import org.springframework.web.bind.annotation.*;

// Expõe a primeira rota da aula e a verificação do servidor.
@RestController
public class HelloController {
  @GetMapping("/hello")
  // Responde ao GET /hello com a mensagem inicial da aula.
  public String hello() {
    return "Hello, World!";
  }

  @GetMapping("/api/health")
  // Informa se a API está respondendo.
  public Map<String, String> health() {
    return Map.of("status", "ok", "backend", "Java / Spring Boot");
  }
}
