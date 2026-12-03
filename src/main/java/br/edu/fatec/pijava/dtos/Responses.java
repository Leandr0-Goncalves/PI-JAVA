package br.edu.fatec.pijava.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class Responses {
  private Responses() {}

  public record UserView(
      String id,
      String name,
      String email,
      String role,
      boolean active,
      String departmentId,
      Instant createdAt,
      Instant updatedAt) {}

  public record DepartmentView(
      String id, String name, String description, boolean active, Instant createdAt) {}

  public record MaterialView(
      Long id,
      String name,
      String description,
      @JsonProperty("unit_type") String unitType,
      String unit,
      @JsonProperty("unit_amount") BigDecimal unitAmount,
      String size,
      boolean perishable,
      @JsonProperty("current_stock") int currentStock,
      @JsonProperty("minimum_stock") int minimumStock,
      boolean active,
      Instant createdAt,
      Instant updatedAt) {}

  public record LotView(
      Long id,
      @JsonProperty("material_id") Long materialId,
      @JsonProperty("lot_number") String lotNumber,
      @JsonProperty("expiration_date") LocalDate expirationDate,
      @JsonProperty("current_quantity") int currentQuantity) {}

  public record LowStock(
      String id,
      String name,
      String unit,
      int currentStock,
      int minimumStock,
      int missingQuantity) {}

  public record AvailableMaterial(String id, String name, String unit, int currentStock) {}

  public record RequisitionItemView(String materialId, String name, String unit, int quantity) {}

  public record RequisitionView(
      String id,
      String status,
      String notes,
      Instant createdAt,
      String requesterName,
      String departmentName,
      List<RequisitionItemView> items) {}

  public record Availability(
      String materialId, String name, String unit, int requestedQuantity, int availableQuantity) {}

  public record MovementView(
      String id,
      Long materialId,
      Long userId,
      String materialName,
      String userName,
      String type,
      int quantity,
      String notes,
      Long lotId,
      Instant occurredAt) {}

  public record AuditView(
      String id,
      String actorId,
      String actorName,
      String action,
      String targetType,
      String targetId,
      Object details,
      Instant occurredAt) {}

  public record HistorySummary(
      long totalCount, long entryCount, long exitCount, long entryQuantity, long exitQuantity) {}

  public record Bucket(String period, long entryQuantity, long exitQuantity) {}

  public record TopMaterial(String id, String materialName, long quantity, long activityCount) {}

  public record History(
      List<MovementView> movements,
      HistorySummary summary,
      List<Bucket> buckets,
      List<TopMaterial> topExited,
      List<TopMaterial> topRequested,
      int page,
      int pageSize) {}

  public record Dashboard(
      long productCount,
      long pendingRequisitionsCount,
      long lowStockCount,
      List<LowStock> lowStockMaterials,
      List<MovementView> recentMovements) {}
}
