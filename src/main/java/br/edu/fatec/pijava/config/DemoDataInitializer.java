package br.edu.fatec.pijava.config;

import br.edu.fatec.pijava.repositories.UserRepository;
import javax.sql.DataSource;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Carrega os dados iniciais quando ainda não existem usuários.
@Component
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true")
public class DemoDataInitializer implements ApplicationRunner {
  private final UserRepository users;
  private final DataSource dataSource;

  public DemoDataInitializer(UserRepository users, DataSource dataSource) {
    this.users = users;
    this.dataSource = dataSource;
  }

  @Override
  @Transactional
  // Executa data.sql somente se o banco ainda não tiver usuários.
  public void run(ApplicationArguments args) {
    if (users.count() != 0) return;
    var populator = new ResourceDatabasePopulator(new ClassPathResource("data.sql"));
    populator.setSqlScriptEncoding("UTF-8");
    populator.execute(dataSource);
  }
}
