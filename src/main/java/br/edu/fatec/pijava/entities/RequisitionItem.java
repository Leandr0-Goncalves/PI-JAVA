package br.edu.fatec.pijava.entities;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@org.hibernate.annotations.Check(constraints = "quantity > 0")
@Table(
    name = "requisition_items",
    uniqueConstraints = @UniqueConstraint(columnNames = {"requisition_id", "material_id"}))
public class RequisitionItem extends BaseEntity {
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "requisition_id", nullable = false)
  private Requisition requisition;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "material_id", nullable = false)
  private Material material;

  @Column(nullable = false)
  private int quantity = 0;

  public RequisitionItem() {}

  public Requisition getRequisition() {
    return requisition;
  }

  public void setRequisition(Requisition value) {
    this.requisition = value;
  }

  public Material getMaterial() {
    return material;
  }

  public void setMaterial(Material value) {
    this.material = value;
  }

  public int getQuantity() {
    return quantity;
  }

  public void setQuantity(int value) {
    this.quantity = value;
  }
}
