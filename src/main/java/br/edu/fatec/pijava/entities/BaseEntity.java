package br.edu.fatec.pijava.entities;

import jakarta.persistence.*;
import java.time.Instant;

// Compartilha o identificador e as datas entre as entidades.
@MappedSuperclass
public abstract class BaseEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  // O banco gera o ID ao inserir o registro.
  private Long id;

  @Column(nullable = false, updatable = false)
  // A data de criação não muda nas atualizações.
  private Instant createdAt = Instant.now();

  @Column(nullable = false)
  // A atualização recebe uma nova data automaticamente.
  private Instant updatedAt = Instant.now();

  public Long getId() {
    return id;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  @PreUpdate
  protected void onUpdate() {
    updatedAt = Instant.now();
  }
}
