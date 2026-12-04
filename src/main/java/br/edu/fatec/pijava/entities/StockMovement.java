package br.edu.fatec.pijava.entities;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

// Registra uma entrada ou saída de material.
@Entity
@org.hibernate.annotations.Check(constraints = "quantity > 0")
@Table(
    name = "stock_movements",
    indexes = @Index(name = "ix_movements_created", columnList = "created_at"))
public class StockMovement extends BaseEntity {
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "material_id", nullable = false)
  // Identifica o material cuja quantidade foi movimentada.
  private Material material;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  // Identifica o responsável pela movimentação.
  private User user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "lot_id")
  // Relaciona a movimentação ao lote utilizado.
  private MaterialLot lot;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "requisition_id")
  // Relaciona a saída ao pedido aprovado, quando existir.
  private Requisition requisition;

  @Column(nullable = false, length = 20)
  private String type;

  @Column(nullable = false)
  private int quantity = 0;

  @Column(length = 2200)
  private String notes;

  public StockMovement() {}

  public Material getMaterial() {
    return material;
  }

  public void setMaterial(Material value) {
    this.material = value;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User value) {
    this.user = value;
  }

  public MaterialLot getLot() {
    return lot;
  }

  public void setLot(MaterialLot value) {
    this.lot = value;
  }

  public Requisition getRequisition() {
    return requisition;
  }

  public void setRequisition(Requisition value) {
    this.requisition = value;
  }

  public String getType() {
    return type;
  }

  public void setType(String value) {
    this.type = value;
  }

  public int getQuantity() {
    return quantity;
  }

  public void setQuantity(int value) {
    this.quantity = value;
  }

  public String getNotes() {
    return notes;
  }

  public void setNotes(String value) {
    this.notes = value;
  }
}
