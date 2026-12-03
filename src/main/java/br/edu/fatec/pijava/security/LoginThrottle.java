package br.edu.fatec.pijava.security;

import br.edu.fatec.pijava.exceptions.ApiException;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class LoginThrottle {
  private record Attempt(int count, Instant start) {}

  private final Map<String, Attempt> attempts = new HashMap<>();

  public synchronized void check(String address) {
    Instant cutoff = Instant.now().minusSeconds(900);
    attempts.entrySet().removeIf(e -> e.getValue().start().isBefore(cutoff));
    var a = attempts.get(address);
    if (a != null && a.count() >= 10)
      throw new ApiException(429, "Muitas tentativas. Aguarde 15 minutos e tente novamente.");
    if (attempts.size() >= 10000 && a == null)
      throw new ApiException(429, "Muitas tentativas. Tente novamente mais tarde.");
    attempts.put(
        address, a == null ? new Attempt(1, Instant.now()) : new Attempt(a.count() + 1, a.start()));
  }

  public synchronized void success(String address) {
    attempts.remove(address);
  }
}
