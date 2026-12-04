package br.edu.fatec.pijava.entities;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

// Representa um lote e sua quantidade disponível.
@Entity
@org.hibernate.annotations.Check(constraints = "current_quantity >= 0")
@Table(
    name = "material_lots",
    uniqueConstraints =
        @UniqueConstraint(columnNames = {"material_id", "lot_number", "expiration_date"}))
public class MaterialLot extends BaseEntity {
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "material_id", nullable = false)
  // A chave material_id aponta para o material deste lote.
  private Material material;

  @Column(nullable = false, length = 100)
  private String lotNumber;

  // Materiais sem validade podem manter esta data vazia.
  private LocalDate expirationDate;

  @Column(nullable = false)
  // Controla apenas a quantidade disponível neste lote.
  private int currentQuantity = 0;

  public MaterialLot() {}

  public Material getMaterial() {
    return material;
  }

  public void setMaterial(Material value) {
    this.material = value;
  }

  public String getLotNumber() {
    return lotNumber;
  }

  public void setLotNumber(String value) {
    this.lotNumber = value;
  }

  public LocalDate getExpirationDate() {
    return expirationDate;
  }

  public void setExpirationDate(LocalDate value) {
    this.expirationDate = value;
  }

  public int getCurrentQuantity() {
    return currentQuantity;
  }

  public void setCurrentQuantity(int value) {
    this.currentQuantity = value;
  }
}
