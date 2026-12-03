package br.edu.fatec.pijava.security;

import br.edu.fatec.pijava.entities.User;
import br.edu.fatec.pijava.exceptions.ApiException;
import jakarta.servlet.http.HttpServletRequest;

public final class Access {
  private Access() {}

  public static User user(HttpServletRequest request) {
    return (User) request.getAttribute("currentUser");
  }

  public static void admin(User u) {
    if (!"admin".equals(u.getRole()))
      throw new ApiException(403, "Apenas administradores podem realizar esta operação.");
  }

  public static void stock(User u) {
    if (!"admin".equals(u.getRole()) && !"stock_manager".equals(u.getRole()))
      throw new ApiException(
          403, "Apenas administradores e responsáveis pelo estoque podem realizar esta operação.");
  }

  public static void requester(User u) {
    if (!"requester".equals(u.getRole()))
      throw new ApiException(403, "Apenas solicitantes podem consultar suas requisições.");
  }
}
