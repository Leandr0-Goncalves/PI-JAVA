package br.edu.fatec.pijava.controllers;

import br.edu.fatec.pijava.dtos.Requests.*;
import br.edu.fatec.pijava.security.Access;
import br.edu.fatec.pijava.services.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requisitions")
public class RequisitionController {
  private final RequisitionService service;
  private final MaterialService materials;

  public RequisitionController(RequisitionService service, MaterialService materials) {
    this.service = service;
    this.materials = materials;
  }

  @GetMapping
  public Object all(HttpServletRequest req) {
    Access.stock(Access.user(req));
    return Map.of("requisitions", service.list(Access.user(req), false));
  }

  @GetMapping("/mine")
  public Object mine(HttpServletRequest req) {
    Access.requester(Access.user(req));
    return Map.of("requisitions", service.list(Access.user(req), true));
  }

  @GetMapping("/pending/count")
  public Object pending(HttpServletRequest req) {
    Access.stock(Access.user(req));
    return Map.of("count", service.pending(Access.user(req)));
  }

  @GetMapping("/materials")
  public Object materials() {
    return Map.of("materials", materials.available());
  }

  @GetMapping("/{id}")
  public Object one(@PathVariable Long id, HttpServletRequest req) {
    return Map.of("requisition", service.find(id, Access.user(req)));
  }

  @PostMapping
  public ResponseEntity<?> create(@Valid @RequestBody NewRequisition body, HttpServletRequest req) {
    return ResponseEntity.status(201).body(service.create(body, Access.user(req)));
  }

  @PostMapping("/{id}/review")
  public Object review(
      @PathVariable Long id, @Valid @RequestBody Review body, HttpServletRequest req) {
    Access.admin(Access.user(req));
    return service.review(id, body, Access.user(req));
  }
}
