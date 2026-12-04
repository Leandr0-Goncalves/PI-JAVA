package br.edu.fatec.pijava.security;

import br.edu.fatec.pijava.exceptions.ApiException;
import br.edu.fatec.pijava.services.AuthService;
import jakarta.servlet.http.*;
import java.net.URI;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// Verifica a origem da chamada e a sessão antes de acessar a API.
@Component
public class SessionInterceptor implements HandlerInterceptor {
  private final AuthService auth;

  public SessionInterceptor(AuthService auth) {
    this.auth = auth;
  }

  @Override
  // Recusa chamadas sem proteção ou sem uma sessão válida.
  public boolean preHandle(
      HttpServletRequest request, HttpServletResponse response, Object handler) {
    response.setHeader("Cache-Control", "no-store");
    response.setHeader("X-Content-Type-Options", "nosniff");
    response.setHeader("Referrer-Policy", "same-origin");
    if (!Set.of("GET", "HEAD", "OPTIONS").contains(request.getMethod())) {
      if (!"XMLHttpRequest".equals(request.getHeader("X-Requested-With")))
        throw new ApiException(403, "Cabeçalho de proteção da requisição ausente.");
      String origin = request.getHeader("Origin");
      if (origin != null) {
        try {
          var uri = URI.create(origin);
          int port =
              uri.getPort() < 0 ? ("https".equals(uri.getScheme()) ? 443 : 80) : uri.getPort();
          if (!request.getScheme().equals(uri.getScheme())
              || !request.getServerName().equalsIgnoreCase(uri.getHost())
              || request.getServerPort() != port) throw new IllegalArgumentException();
        } catch (IllegalArgumentException e) {
          throw new ApiException(403, "Origem da requisição não permitida.");
        }
      }
    }
    // Libera as rotas públicas antes de exigir a sessão.
    String path = request.getRequestURI();
    if (path.equals("/api/health")
        || path.equals("/api/auth/login")
        || path.equals("/api/auth/logout")) return true;
    var session = request.getSession(false);
    if (session == null || session.getAttribute("userId") == null)
      throw new ApiException(401, "Autenticação necessária.");
    var u =
        auth.sessionUser(
            (Long) session.getAttribute("userId"), (Integer) session.getAttribute("version"));
    request.setAttribute("currentUser", u);
    return true;
  }
}
