package br.edu.fatec.pijava;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Confere se o contexto Spring inicia com a configuração de teste.
@SpringBootTest
@ActiveProfiles("test")
class PiJavaApplicationTests {

  @Test
  void contextLoads() {}
}
