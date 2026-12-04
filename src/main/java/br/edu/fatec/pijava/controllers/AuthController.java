package br.edu.fatec.pijava.controllers;

import br.edu.fatec.pijava.dtos.Requests.Login;
import br.edu.fatec.pijava.mappers.ApiMapper;
import br.edu.fatec.pijava.security.*;
import br.edu.fatec.pijava.services.AuthService;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Controla o login, a sessão atual e o logout.
@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService auth;
  private final LoginThrottle throttle;

  public AuthController(AuthService auth, LoginThrottle throttle) {
    this.auth = auth;
    this.throttle = throttle;
  }

  @PostMapping("/login")
  // Autentica o usuário e cria uma nova sessão.
  public Map<String, ?> login(@Valid @RequestBody Login body, HttpServletRequest request) {
    throttle.check(request.getRemoteAddr());
    var user = auth.login(body);
    throttle.success(request.getRemoteAddr());
    // Substitui a sessão anterior após autenticar.
    var old = request.getSession(false);
    if (old != null) old.invalidate();
    var session = request.getSession(true);
    session.setAttribute("userId", user.getId());
    session.setAttribute("version", user.getSessionVersion());
    return Map.of("user", ApiMapper.user(user));
  }

  @GetMapping("/me")
  // Retorna os dados do usuário autenticado.
  public Map<String, ?> me(HttpServletRequest request) {
    return Map.of("user", ApiMapper.user(Access.user(request)));
  }

  @PostMapping("/logout")
  // Encerra a sessão e remove o cookie de acesso.
  public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
    var session = request.getSession(false);
    if (session != null) {
      Object id = session.getAttribute("userId");
      if (id instanceof Long userId) auth.logout(userId);
      session.invalidate();
    }
    var cookie = new Cookie("pi_java_session", "");
    cookie.setPath("/");
    cookie.setHttpOnly(true);
    cookie.setMaxAge(0);
    response.addCookie(cookie);
    return ResponseEntity.noContent().build();
  }
}
