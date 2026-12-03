package br.edu.fatec.pijava.entities;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "requisitions")
public class Requisition extends BaseEntity {
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "requester_id", nullable = false)
  private User requester;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "department_id")
  private Department department;

  @Column(nullable = false, length = 20)
  private String status = "pending";

  @Column(length = 2000)
  private String notes;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reviewed_by")
  private User reviewedBy;

  private Instant reviewedAt;

  @OneToMany(mappedBy = "requisition", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<RequisitionItem> items = new ArrayList<>();

  public Requisition() {}

  public User getRequester() {
    return requester;
  }

  public void setRequester(User value) {
    this.requester = value;
  }

  public Department getDepartment() {
    return department;
  }

  public void setDepartment(Department value) {
    this.department = value;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String value) {
    this.status = value;
  }

  public String getNotes() {
    return notes;
  }

  public void setNotes(String value) {
    this.notes = value;
  }

  public User getReviewedBy() {
    return reviewedBy;
  }

  public void setReviewedBy(User value) {
    this.reviewedBy = value;
  }

  public Instant getReviewedAt() {
    return reviewedAt;
  }

  public void setReviewedAt(Instant value) {
    this.reviewedAt = value;
  }

  public List<RequisitionItem> getItems() {
    return items;
  }

  public void setItems(List<RequisitionItem> value) {
    this.items = value;
  }
}
