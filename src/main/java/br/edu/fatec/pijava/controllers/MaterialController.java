package br.edu.fatec.pijava.controllers;

import br.edu.fatec.pijava.dtos.Requests.*;
import br.edu.fatec.pijava.security.Access;
import br.edu.fatec.pijava.services.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Recebe as rotas HTTP de materiais e estoque.
@RestController
@RequestMapping("/api/materials")
public class MaterialController {
  private final MaterialService materials;
  private final StockService stock;

  public MaterialController(MaterialService materials, StockService stock) {
    this.materials = materials;
    this.stock = stock;
  }

  @GetMapping
  // Lista os materiais pelo caminho GET /api/materials.
  public Object all() {
    return Map.of("materials", materials.findAll());
  }

  @GetMapping("/low-stock")
  // Consulta os materiais que atingiram o estoque mínimo.
  public Object low() {
    return Map.of("materials", materials.lowStock());
  }

  @GetMapping("/{id}")
  // Usa o ID da URL para buscar um único material.
  public Object one(@PathVariable Long id) {
    return Map.of("material", materials.findById(id));
  }

  @GetMapping("/{id}/lots")
  // Lista os lotes vinculados ao material da URL.
  public Object lots(@PathVariable Long id) {
    return materials.lots(id);
  }

  @GetMapping("/{id}/movements")
  // Consulta as movimentações de um material.
  public Object history(@PathVariable Long id) {
    return Map.of("movements", stock.history(id));
  }

  @PostMapping
  // Valida o JSON e devolve o cadastro criado com HTTP 201.
  public ResponseEntity<?> create(@Valid @RequestBody MaterialInput body, HttpServletRequest req) {
    Access.stock(Access.user(req));
    var m = materials.save(body, null, Access.user(req));
    return ResponseEntity.created(URI.create("/api/materials/" + m.id()))
        .body(Map.of("material", m));
  }

  @RequestMapping(
      value = "/{id}",
      method = {RequestMethod.PATCH, RequestMethod.PUT})
  // Atualiza o cadastro identificado na URL.
  public Object update(
      @PathVariable Long id, @Valid @RequestBody MaterialInput body, HttpServletRequest req) {
    Access.stock(Access.user(req));
    return Map.of("material", materials.save(body, id, Access.user(req)));
  }

  @DeleteMapping("/{id}")
  // Desativa o material e mantém seu histórico.
  public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest req) {
    Access.stock(Access.user(req));
    materials.delete(id, Access.user(req));
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/entries")
  // Registra a entrada com quantidade, lote e validade.
  public ResponseEntity<?> entry(@Valid @RequestBody Entry body, HttpServletRequest req) {
    Access.stock(Access.user(req));
    return ResponseEntity.status(201).body(stock.entry(body, Access.user(req)));
  }

  @PostMapping("/{id}/movements")
  // Encaminha a saída manual para o serviço de estoque.
  public ResponseEntity<?> movement(
      @PathVariable Long id, @Valid @RequestBody Movement body, HttpServletRequest req) {
    Access.stock(Access.user(req));
    return ResponseEntity.status(201).body(stock.exit(id, body, Access.user(req)));
  }
}
