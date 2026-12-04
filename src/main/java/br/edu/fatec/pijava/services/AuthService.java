package br.edu.fatec.pijava.services;

import br.edu.fatec.pijava.dtos.*;
import br.edu.fatec.pijava.entities.User;
import br.edu.fatec.pijava.exceptions.ApiException;
import br.edu.fatec.pijava.repositories.UserRepository;
import br.edu.fatec.pijava.security.Passwords;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Valida credenciais e confere a validade das sessões.
@Service
@Transactional
public class AuthService {
  private final UserRepository users;
  private final AuditService audit;
  private final String dummyHash = Passwords.hash("dummy-password-for-timing");

  public AuthService(UserRepository users, AuditService audit) {
    this.users = users;
    this.audit = audit;
  }

  // Compara a senha informada e recusa contas inativas.
  public User login(Requests.Login input) {
    var u = users.findByEmailIgnoreCase(input.email().trim()).orElse(null);
    boolean valid =
        Passwords.matches(input.password(), u == null ? dummyHash : u.getPasswordHash());
    if (u == null || !u.getActive() || !valid)
      throw new ApiException(401, "E-mail ou senha inválidos.");
    audit.record(u, "auth.login", "user", u.getId(), Map.of());
    return u;
  }

  @Transactional(readOnly = true)
  // Confere o usuário e a versão da sessão a cada acesso.
  public User sessionUser(Long id, Integer version) {
    var u = users.findById(id).orElseThrow(() -> new ApiException(401, "Sessão encerrada."));
    if (!u.getActive() || version == null || u.getSessionVersion() != version)
      throw new ApiException(401, "Sessão encerrada ou usuário inativo.");
    return u;
  }

  // Registra o encerramento da sessão na auditoria.
  public void logout(Long id) {
    users.findById(id).ifPresent(u -> audit.record(u, "auth.logout", "user", id, Map.of()));
  }
}
