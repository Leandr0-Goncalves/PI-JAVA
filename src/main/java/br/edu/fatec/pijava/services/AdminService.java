package br.edu.fatec.pijava.services;

import br.edu.fatec.pijava.dtos.Requests.*;
import br.edu.fatec.pijava.dtos.Responses.*;
import br.edu.fatec.pijava.entities.*;
import br.edu.fatec.pijava.exceptions.ApiException;
import br.edu.fatec.pijava.mappers.ApiMapper;
import br.edu.fatec.pijava.repositories.*;
import br.edu.fatec.pijava.security.Passwords;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Aplica as regras dos cadastros de usuários e setores.
@Service
@Transactional
public class AdminService {
  private final UserRepository users;
  private final DepartmentRepository departments;
  private final AuditService audit;

  public AdminService(UserRepository users, DepartmentRepository departments, AuditService audit) {
    this.users = users;
    this.departments = departments;
    this.audit = audit;
  }

  @Transactional(readOnly = true)
  public List<UserView> users() {
    return users.findAllByOrderByNameAscIdAsc().stream().map(ApiMapper::user).toList();
  }

  @Transactional(readOnly = true)
  public List<DepartmentView> departments() {
    return departments.findAllByOrderByNameAscIdAsc().stream().map(ApiMapper::department).toList();
  }

  @Transactional(readOnly = true)
  public UserView user(Long id) {
    return ApiMapper.user(findUser(id));
  }

  @Transactional(readOnly = true)
  public DepartmentView department(Long id) {
    return ApiMapper.department(findDepartment(id));
  }

  private User findUser(Long id) {
    return users.findById(id).orElseThrow(() -> ApiException.missing("Usuário não encontrado."));
  }

  private Department findDepartment(Long id) {
    return departments
        .findById(id)
        .orElseThrow(() -> ApiException.missing("Setor não encontrado."));
  }

  // Evita nomes de setor repetidos antes de cadastrar.
  public DepartmentView createDepartment(DepartmentInput input, User actor) {
    String name = input.name().trim();
    if (departments.existsByNameIgnoreCase(name))
      throw ApiException.conflict("Já existe um setor com esse nome.");
    var d = new Department();
    d.setName(name);
    d.setDescription(ApiMapper.text(input.description()));
    if (input.active() != null) d.setActive(input.active());
    departments.saveAndFlush(d);
    audit.record(actor, "departments.create", "department", d.getId(), Map.of("name", name));
    return ApiMapper.department(d);
  }

  // Atualiza o setor e registra a alteração.
  public DepartmentView updateDepartment(
      Long id, DepartmentPatch input, boolean descriptionPresent, User actor) {
    var d =
        departments.lockById(id).orElseThrow(() -> ApiException.missing("Setor não encontrado."));
    if (input.name() != null) {
      String name = input.name().trim();
      if (name.isEmpty()) throw ApiException.invalid("Nome do setor inválido.");
      if (!name.equalsIgnoreCase(d.getName()) && departments.existsByNameIgnoreCase(name))
        throw ApiException.conflict("Já existe um setor com esse nome.");
      d.setName(name);
    }
    if (descriptionPresent) d.setDescription(ApiMapper.text(input.description()));
    if (input.active() != null) d.setActive(input.active());
    audit.record(actor, "departments.update", "department", id, Map.of());
    return ApiMapper.department(d);
  }

  // Associa o setor e protege a senha antes de salvar a conta.
  public UserView createUser(NewUser input, User actor) {
    if (input.name().isBlank()) throw ApiException.invalid("Nome inválido.");
    String email = input.email().trim().toLowerCase(Locale.ROOT);
    if (users.existsByEmailIgnoreCase(email))
      throw ApiException.conflict("Já existe um usuário com esse e-mail.");
    var u = new User();
    u.setName(input.name().trim());
    u.setEmail(email);
    u.setRole(input.role());
    u.setPasswordHash(Passwords.hash(input.password()));
    u.setDepartment(input.departmentId() == null ? null : findDepartment(input.departmentId()));
    if (input.active() != null) u.setActive(input.active());
    users.saveAndFlush(u);
    audit.record(
        actor, "users.create", "user", u.getId(), Map.of("email", email, "role", u.getRole()));
    return ApiMapper.user(u);
  }

  // Protege o último administrador e revoga sessões quando necessário.
  public UserView updateUser(Long id, UserPatch input, boolean departmentPresent, User actor) {
    // Serializa mudanças que podem afetar o último administrador.
    var locked = users.lockAllUsers();
    var u =
        locked.stream()
            .filter(v -> v.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> ApiException.missing("Usuário não encontrado."));
    if (id.equals(actor.getId())
        && ((input.role() != null && !input.role().equals(u.getRole()))
            || Boolean.FALSE.equals(input.active())))
      throw ApiException.invalid(
          "Não é permitido alterar o próprio perfil ou desativar a própria conta.");
    String role = input.role() == null ? u.getRole() : input.role();
    boolean active = input.active() == null ? u.getActive() : input.active();
    if (u.getActive()
        && "admin".equals(u.getRole())
        && (!active || !"admin".equals(role))
        && locked.stream().filter(v -> v.getActive() && "admin".equals(v.getRole())).count() <= 1)
      throw ApiException.invalid("O sistema precisa manter pelo menos um administrador ativo.");
    if (input.name() != null) {
      if (input.name().isBlank()) throw ApiException.invalid("Nome inválido.");
      u.setName(input.name().trim());
    }
    if (input.email() != null) {
      if (input.email().isBlank()) throw ApiException.invalid("E-mail inválido.");
      String email = input.email().trim().toLowerCase(Locale.ROOT);
      if (!u.getEmail().equalsIgnoreCase(email) && users.existsByEmailIgnoreCase(email))
        throw ApiException.conflict("Já existe um usuário com esse e-mail.");
      u.setEmail(email);
    }
    boolean revoke =
        input.password() != null || !role.equals(u.getRole()) || active != u.getActive();
    u.setRole(role);
    u.setActive(active);
    // Só altera o vínculo com o setor quando o campo foi enviado.
    if (departmentPresent)
      u.setDepartment(input.departmentId() == null ? null : findDepartment(input.departmentId()));
    if (input.password() != null) {
      u.setPasswordHash(Passwords.hash(input.password()));
      audit.record(actor, "users.password_reset", "user", id, Map.of());
    }
    if (revoke) u.setSessionVersion(u.getSessionVersion() + 1);
    audit.record(actor, "users.update", "user", id, Map.of());
    return ApiMapper.user(u);
  }
}
