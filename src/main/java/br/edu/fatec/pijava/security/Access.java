package br.edu.fatec.pijava.security;

import br.edu.fatec.pijava.entities.User;
import br.edu.fatec.pijava.exceptions.ApiException;
import jakarta.servlet.http.HttpServletRequest;

// Centraliza as permissões dos perfis do sistema.
public final class Access {
  private Access() {}

  // Lê o usuário já validado pelo interceptor.
  public static User user(HttpServletRequest request) {
    return (User) request.getAttribute("currentUser");
  }

  // Exige o perfil de administrador.
  public static void admin(User u) {
    if (!"admin".equals(u.getRole()))
      throw new ApiException(403, "Apenas administradores podem realizar esta operação.");
  }

  // Permite operações ao administrador e ao almoxarifado.
  public static void stock(User u) {
    if (!"admin".equals(u.getRole()) && !"stock_manager".equals(u.getRole()))
      throw new ApiException(
          403, "Apenas administradores e responsáveis pelo estoque podem realizar esta operação.");
  }

  // Exige o perfil de solicitante.
  public static void requester(User u) {
    if (!"requester".equals(u.getRole()))
      throw new ApiException(403, "Apenas solicitantes podem consultar suas requisições.");
  }
}
