package br.edu.fatec.pijava;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

// Confere a gravação imediata do H2 no perfil local.
@SpringBootTest(
    properties = {
      "app.demo.enabled=false",
      "spring.h2.console.enabled=false",
      "spring.jpa.hibernate.ddl-auto=create-drop"
    })
@ActiveProfiles("local")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class LocalDurabilityTests {
  @Autowired JdbcTemplate jdbc;

  // Usa as opções locais com um arquivo de banco exclusivo do teste.
  @DynamicPropertySource
  static void isolateLocalDatabase(DynamicPropertyRegistry registry) throws IOException {
    var settings = new Properties();
    try (var stream =
        LocalDurabilityTests.class.getResourceAsStream("/application-local.properties")) {
      if (stream == null) throw new IOException("Configuração local não encontrada.");
      settings.load(stream);
    }
    String isolated =
        settings
            .getProperty("spring.datasource.url")
            .replace("./data/estoque", "./target/durability/estoque");
    registry.add("spring.datasource.url", () -> isolated);
  }

  @Test
  void localProfileFlushesEveryCommitImmediately() {
    var delays =
        jdbc.queryForList(
            "SELECT SETTING_VALUE FROM INFORMATION_SCHEMA.SETTINGS WHERE"
                + " SETTING_NAME='WRITE_DELAY'",
            String.class);
    assertThat(delays).isNotEmpty().containsOnly("0");
  }
}
