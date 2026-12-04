package br.edu.fatec.pijava.entities;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

// Armazena o registro de uma ação realizada no sistema.
@Entity
@Table(name = "audit_logs")
public class AuditLog extends BaseEntity {
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "actor_id")
  // Identifica o usuário que executou a ação.
  private User actor;

  @Column(nullable = false, length = 80)
  private String action;

  @Column(nullable = false, length = 50)
  private String targetType;

  @Column(length = 50)
  private String targetId;

  @Column(nullable = false, length = 4000)
  // Guarda informações complementares da ação em JSON.
  private String details = "{}";

  public AuditLog() {}

  public User getActor() {
    return actor;
  }

  public void setActor(User value) {
    this.actor = value;
  }

  public String getAction() {
    return action;
  }

  public void setAction(String value) {
    this.action = value;
  }

  public String getTargetType() {
    return targetType;
  }

  public void setTargetType(String value) {
    this.targetType = value;
  }

  public String getTargetId() {
    return targetId;
  }

  public void setTargetId(String value) {
    this.targetId = value;
  }

  public String getDetails() {
    return details;
  }

  public void setDetails(String value) {
    this.details = value;
  }
}
