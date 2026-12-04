package br.edu.fatec.pijava.controllers;

import br.edu.fatec.pijava.security.Access;
import br.edu.fatec.pijava.services.HistoryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

// Expõe os resumos do dashboard e o histórico de movimentações.
@RestController
@RequestMapping("/api")
public class HistoryController {
  private final HistoryService service;

  public HistoryController(HistoryService service) {
    this.service = service;
  }

  @GetMapping("/dashboard")
  // Entrega os totais exibidos na visão geral.
  public Object dashboard(HttpServletRequest req) {
    return service.dashboard(Access.user(req));
  }

  @GetMapping("/movements")
  // Recebe período e paginação para consultar o histórico.
  public Object movements(
      @RequestParam String from,
      @RequestParam String to,
      @RequestParam String bucket,
      @RequestParam String timeZone,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "50") int pageSize,
      HttpServletRequest req) {
    return service.history(from, to, bucket, timeZone, page, pageSize, Access.user(req));
  }
}
