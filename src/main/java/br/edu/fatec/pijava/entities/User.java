package br.edu.fatec.pijava.entities;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

// Representa a conta, o perfil e o setor de cada usuário.
@Entity
@Table(name = "app_users")
public class User extends BaseEntity {
  @Column(nullable = false, length = 160)
  private String name;

  @Column(nullable = false, unique = true, length = 254)
  private String email;

  @Column(nullable = false, length = 255)
  // Armazena o hash, sem guardar a senha em texto puro.
  private String passwordHash;

  @Column(nullable = false, length = 20)
  private String role;

  @Column(nullable = false)
  private boolean active = true;

  @Column(nullable = false)
  // Mudar esta versão invalida as sessões antigas.
  private int sessionVersion = 0;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "department_id")
  // A chave department_id associa a conta ao seu setor.
  private Department department;

  @OneToMany(mappedBy = "requester")
  // Um usuário pode criar várias requisições.
  private List<Requisition> requisitions = new ArrayList<>();

  public User() {}

  public String getName() {
    return name;
  }

  public void setName(String value) {
    this.name = value;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String value) {
    this.email = value;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public void setPasswordHash(String value) {
    this.passwordHash = value;
  }

  public String getRole() {
    return role;
  }

  public void setRole(String value) {
    this.role = value;
  }

  public boolean getActive() {
    return active;
  }

  public void setActive(boolean value) {
    this.active = value;
  }

  public int getSessionVersion() {
    return sessionVersion;
  }

  public void setSessionVersion(int value) {
    this.sessionVersion = value;
  }

  public Department getDepartment() {
    return department;
  }

  public void setDepartment(Department value) {
    this.department = value;
  }

  public List<Requisition> getRequisitions() {
    return requisitions;
  }

  public void setRequisitions(List<Requisition> value) {
    this.requisitions = value;
  }
}
