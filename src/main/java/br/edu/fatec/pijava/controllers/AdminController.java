package br.edu.fatec.pijava.controllers;

import br.edu.fatec.pijava.dtos.Requests.*;
import br.edu.fatec.pijava.exceptions.ApiException;
import br.edu.fatec.pijava.security.Access;
import br.edu.fatec.pijava.services.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import java.net.URI;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.*;

// Expõe os cadastros administrativos de usuários e setores.
@RestController
@RequestMapping("/api")
public class AdminController {
  private final AdminService admin;
  private final AuditService audit;
  private final ObjectMapper json;
  private final Validator validator;

  public AdminController(
      AdminService admin, AuditService audit, ObjectMapper json, Validator validator) {
    this.admin = admin;
    this.audit = audit;
    this.json = json;
    this.validator = validator;
  }

  @GetMapping("/users")
  // Lista usuários para o administrador.
  public Object users(HttpServletRequest req) {
    Access.admin(Access.user(req));
    return Map.of("users", admin.users());
  }

  @GetMapping("/users/{id}")
  // Busca uma conta pelo ID da URL.
  public Object user(@PathVariable Long id, HttpServletRequest req) {
    Access.admin(Access.user(req));
    return Map.of("user", admin.user(id));
  }

  @PostMapping("/users")
  // Valida os dados e cadastra uma conta.
  public ResponseEntity<?> newUser(@Valid @RequestBody NewUser body, HttpServletRequest req) {
    Access.admin(Access.user(req));
    var u = admin.createUser(body, Access.user(req));
    return ResponseEntity.created(URI.create("/api/users/" + u.id())).body(Map.of("user", u));
  }

  @RequestMapping(
      value = "/users/{id}",
      method = {RequestMethod.PATCH, RequestMethod.PUT})
  // Distingue setor não informado de setor removido.
  public Object updateUser(
      @PathVariable Long id, @RequestBody JsonNode body, HttpServletRequest req) {
    Access.admin(Access.user(req));
    var input = json.treeToValue(body, UserPatch.class);
    validate(input);
    return Map.of("user", admin.updateUser(id, input, body.has("departmentId"), Access.user(req)));
  }

  @GetMapping("/departments")
  // Lista os setores cadastrados.
  public Object departments(HttpServletRequest req) {
    Access.admin(Access.user(req));
    return Map.of("departments", admin.departments());
  }

  @GetMapping("/departments/{id}")
  // Busca um setor pelo ID da URL.
  public Object department(@PathVariable Long id, HttpServletRequest req) {
    Access.admin(Access.user(req));
    return Map.of("department", admin.department(id));
  }

  @PostMapping("/departments")
  // Valida os dados e cadastra um setor.
  public ResponseEntity<?> newDepartment(
      @Valid @RequestBody DepartmentInput body, HttpServletRequest req) {
    Access.admin(Access.user(req));
    var d = admin.createDepartment(body, Access.user(req));
    return ResponseEntity.created(URI.create("/api/departments/" + d.id()))
        .body(Map.of("department", d));
  }

  @RequestMapping(
      value = "/departments/{id}",
      method = {RequestMethod.PATCH, RequestMethod.PUT})
  // Atualiza os campos enviados para o setor.
  public Object updateDepartment(
      @PathVariable Long id, @RequestBody JsonNode body, HttpServletRequest req) {
    Access.admin(Access.user(req));
    var input = json.treeToValue(body, DepartmentPatch.class);
    validate(input);
    return Map.of(
        "department", admin.updateDepartment(id, input, body.has("description"), Access.user(req)));
  }

  @GetMapping("/audit")
  // Consulta as ações registradas na auditoria.
  public Object audit(@RequestParam(defaultValue = "100") int limit, HttpServletRequest req) {
    Access.admin(Access.user(req));
    return Map.of("events", audit.list(limit));
  }

  // Aplica Bean Validation aos campos de atualização.
  private <T> void validate(T input) {
    if (input == null) throw ApiException.invalid("Informe os campos para atualizar.");
    var violations = validator.validate(input);
    if (!violations.isEmpty())
      throw ApiException.invalid(
          violations.stream()
              .map(v -> v.getPropertyPath() + ": " + v.getMessage())
              .sorted()
              .reduce((a, b) -> a + "; " + b)
              .orElse("Dados inválidos."));
  }
}
