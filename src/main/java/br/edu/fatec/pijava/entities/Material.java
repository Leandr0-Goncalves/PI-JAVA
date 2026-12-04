package br.edu.fatec.pijava.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

// Representa o cadastro e o saldo total de um material.
@Entity
@org.hibernate.annotations.Check(constraints = "current_stock >= 0 and minimum_stock >= 0")
@Table(name = "materials")
public class Material extends BaseEntity {
  @Column(nullable = false, length = 160)
  private String name;

  @Column(length = 2000)
  private String description;

  @Column(nullable = false, length = 10)
  // Distingue materiais por medida ou por tamanho.
  private String unitType;

  @Column(length = 10)
  private String unit;

  @Column(precision = 16, scale = 4)
  private BigDecimal unitAmount;

  @Column(length = 4)
  private String size;

  @Column(nullable = false)
  private boolean perishable = false;

  @Column(nullable = false)
  // Guarda o saldo total e o limite mínimo do material.
  private int currentStock = 0;

  @Column(nullable = false)
  private int minimumStock = 0;

  @Column(nullable = false)
  private boolean active = true;

  @OneToMany(mappedBy = "material")
  // O material pode possuir vários lotes.
  private List<MaterialLot> lots = new ArrayList<>();

  @OneToMany(mappedBy = "material")
  // As movimentações mantêm o histórico deste material.
  private List<StockMovement> movements = new ArrayList<>();

  public Material() {}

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

  public String getUnitType() {
    return unitType;
  }

  public void setUnitType(String value) {
    this.unitType = value;
  }

  public String getUnit() {
    return unit;
  }

  public void setUnit(String value) {
    this.unit = value;
  }

  public BigDecimal getUnitAmount() {
    return unitAmount;
  }

  public void setUnitAmount(BigDecimal value) {
    this.unitAmount = value;
  }

  public String getSize() {
    return size;
  }

  public void setSize(String value) {
    this.size = value;
  }

  public boolean getPerishable() {
    return perishable;
  }

  public void setPerishable(boolean value) {
    this.perishable = value;
  }

  public int getCurrentStock() {
    return currentStock;
  }

  public void setCurrentStock(int value) {
    this.currentStock = value;
  }

  public int getMinimumStock() {
    return minimumStock;
  }

  public void setMinimumStock(int value) {
    this.minimumStock = value;
  }

  public boolean getActive() {
    return active;
  }

  public void setActive(boolean value) {
    this.active = value;
  }

  public List<MaterialLot> getLots() {
    return lots;
  }

  public void setLots(List<MaterialLot> value) {
    this.lots = value;
  }

  public List<StockMovement> getMovements() {
    return movements;
  }

  public void setMovements(List<StockMovement> value) {
    this.movements = value;
  }
}
