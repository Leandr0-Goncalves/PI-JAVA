package br.edu.fatec.pijava;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Inicia o Spring Boot e carrega os componentes da aplicação.
@SpringBootApplication
public class PiJavaApplication {

  public static void main(String[] args) {
    SpringApplication.run(PiJavaApplication.class, args);
  }
}
