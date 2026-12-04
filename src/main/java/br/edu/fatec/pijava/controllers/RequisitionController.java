package br.edu.fatec.pijava.controllers;

import br.edu.fatec.pijava.dtos.Requests.*;
import br.edu.fatec.pijava.security.Access;
import br.edu.fatec.pijava.services.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Recebe as rotas de criação, consulta e análise de requisições.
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
  // Lista os pedidos recebidos pelo almoxarifado.
  public Object all(HttpServletRequest req) {
    Access.stock(Access.user(req));
    return Map.of("requisitions", service.list(Access.user(req), false));
  }

  @GetMapping("/mine")
  // Lista somente os pedidos do solicitante autenticado.
  public Object mine(HttpServletRequest req) {
    Access.requester(Access.user(req));
    return Map.of("requisitions", service.list(Access.user(req), true));
  }

  @GetMapping("/pending/count")
  // Retorna a quantidade de pedidos ainda pendentes.
  public Object pending(HttpServletRequest req) {
    Access.stock(Access.user(req));
    return Map.of("count", service.pending(Access.user(req)));
  }

  @GetMapping("/materials")
  // Disponibiliza materiais ativos para montar o pedido.
  public Object materials() {
    return Map.of("materials", materials.available());
  }

  @GetMapping("/{id}")
  // Busca um pedido e confere a permissão de consulta.
  public Object one(@PathVariable Long id, HttpServletRequest req) {
    return Map.of("requisition", service.find(id, Access.user(req)));
  }

  @PostMapping
  // Valida os itens e cria uma requisição pendente.
  public ResponseEntity<?> create(@Valid @RequestBody NewRequisition body, HttpServletRequest req) {
    return ResponseEntity.status(201).body(service.create(body, Access.user(req)));
  }

  @PostMapping("/{id}/review")
  // Permite ao administrador aprovar ou recusar o pedido.
  public Object review(
      @PathVariable Long id, @Valid @RequestBody Review body, HttpServletRequest req) {
    Access.admin(Access.user(req));
    return service.review(id, body, Access.user(req));
  }
}
