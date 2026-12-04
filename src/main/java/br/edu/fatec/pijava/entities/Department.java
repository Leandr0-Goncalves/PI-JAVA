package br.edu.fatec.pijava.entities;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

// Representa um setor da instituição.
@Entity
@Table(name = "departments")
public class Department extends BaseEntity {
  @Column(nullable = false, unique = true, length = 50)
  private String name;

  @Column(length = 255)
  private String description;

  @Column(nullable = false)
  private boolean active = true;

  @OneToMany(mappedBy = "department")
  // O vínculo é mantido pelo campo department de User.
  private List<User> users = new ArrayList<>();

  public Department() {}

  public String getName() {
    return name;
  }

  public void setName(String value) {
    this.name = value;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String value) {
    this.description = value;
  }

  public boolean getActive() {
    return active;
  }

  public void setActive(boolean value) {
    this.active = value;
  }

  public List<User> getUsers() {
    return users;
  }

  public void setUsers(List<User> value) {
    this.users = value;
  }
}
