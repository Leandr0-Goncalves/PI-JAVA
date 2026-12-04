package br.edu.fatec.pijava.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

// Define os dados devolvidos pela API, sem expor as entidades JPA.
public final class Responses {
  private Responses() {}

  // Devolve a conta sem senha ou hash.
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

  // Mantém os nomes de campos usados pela interface do PI.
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

  // Devolve a quantidade e a validade de cada lote.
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

  // Devolve solicitante, setor e itens em uma única resposta.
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

  // Devolve os dados necessários para consultar o histórico.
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

  // Reúne registros, totais, gráficos e paginação do período.
  public record History(
      List<MovementView> movements,
      HistorySummary summary,
      List<Bucket> buckets,
      List<TopMaterial> topExited,
      List<TopMaterial> topRequested,
      int page,
      int pageSize) {}

  // Reúne os indicadores exibidos na tela inicial.
  public record Dashboard(
      long productCount,
      long pendingRequisitionsCount,
      long lowStockCount,
      List<LowStock> lowStockMaterials,
      List<MovementView> recentMovements) {}
}
