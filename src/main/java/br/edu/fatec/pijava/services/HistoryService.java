package br.edu.fatec.pijava.services;

import br.edu.fatec.pijava.dtos.Responses.*;
import br.edu.fatec.pijava.entities.*;
import br.edu.fatec.pijava.exceptions.ApiException;
import br.edu.fatec.pijava.mappers.ApiMapper;
import br.edu.fatec.pijava.repositories.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Calcula os indicadores e os agrupamentos do histórico.
@Service
@Transactional(readOnly = true)
public class HistoryService {
  private final StockMovementRepository movements;
  private final RequisitionRepository requisitions;
  private final MaterialRepository materials;
  private final MaterialService materialService;
  private final RequisitionService requisitionService;

  public HistoryService(
      StockMovementRepository movements,
      RequisitionRepository requisitions,
      MaterialRepository materials,
      MaterialService materialService,
      RequisitionService requisitionService) {
    this.movements = movements;
    this.requisitions = requisitions;
    this.materials = materials;
    this.materialService = materialService;
    this.requisitionService = requisitionService;
  }

  // Reúne totais, alertas e movimentações recentes.
  public Dashboard dashboard(User actor) {
    var low = materialService.lowStock();
    return new Dashboard(
        materials.count(),
        requisitionService.pending(actor),
        low.size(),
        low.stream().limit(5).toList(),
        movements.findTop6ByOrderByCreatedAtDescIdDesc().stream()
            .map(ApiMapper::movement)
            .toList());
  }

  // Filtra o período e monta totais, grupos e paginação.
  public History history(
      String fromText,
      String toText,
      String bucket,
      String timeZone,
      int page,
      int size,
      User actor) {
    Instant from, to;
    ZoneId zone;
    try {
      from = Instant.parse(fromText);
      to = Instant.parse(toText);
      zone = ZoneId.of(timeZone);
    } catch (RuntimeException e) {
      throw ApiException.invalid("Período ou fuso horário inválido para o histórico.");
    }
    if (!from.isBefore(to)
        || !Set.of("hour", "day", "month").contains(bucket)
        || page < 1
        || page > 100000
        || size < 1
        || size > 1000) throw ApiException.invalid("Filtros inválidos para o histórico.");
    var all =
        movements.findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDescIdDesc(
            from, to);
    var summary =
        new HistorySummary(
            all.size(),
            all.stream().filter(m -> "entry".equals(m.getType())).count(),
            all.stream().filter(m -> "exit".equals(m.getType())).count(),
            sum(all, "entry"),
            sum(all, "exit"));
    // Agrupa as quantidades no fuso horário escolhido.
    var grouped = new TreeMap<LocalDateTime, long[]>();
    for (var m : all) {
      var dt = LocalDateTime.ofInstant(m.getCreatedAt(), zone);
      var key =
          switch (bucket) {
            case "hour" -> dt.truncatedTo(ChronoUnit.HOURS);
            case "month" -> dt.toLocalDate().withDayOfMonth(1).atStartOfDay();
            default -> dt.toLocalDate().atStartOfDay();
          };
      var totals = grouped.computeIfAbsent(key, k -> new long[2]);
      if ("entry".equals(m.getType())) totals[0] += m.getQuantity();
      if ("exit".equals(m.getType())) totals[1] += m.getQuantity();
    }
    var buckets =
        grouped.entrySet().stream()
            .map(e -> new Bucket(e.getKey().toString(), e.getValue()[0], e.getValue()[1]))
            .toList();
    var exited = new HashMap<Long, Stats>();
    all.stream()
        .filter(m -> "exit".equals(m.getType()))
        .forEach(
            m ->
                exited
                    .computeIfAbsent(m.getMaterial().getId(), id -> new Stats(m.getMaterial()))
                    .add(m.getQuantity()));
    // Limita os indicadores pessoais às requisições do solicitante.
    var requested = new HashMap<Long, Stats>();
    for (var r : requisitions.findAllByOrderByCreatedAtAscIdAsc()) {
      if (r.getCreatedAt().isBefore(from)
          || !r.getCreatedAt().isBefore(to)
          || ("requester".equals(actor.getRole())
              && !r.getRequester().getId().equals(actor.getId()))) continue;
      for (var i : r.getItems())
        requested
            .computeIfAbsent(i.getMaterial().getId(), id -> new Stats(i.getMaterial()))
            .add(i.getQuantity());
    }
    return new History(
        all.stream().skip((long) (page - 1) * size).limit(size).map(ApiMapper::movement).toList(),
        summary,
        buckets,
        top(exited),
        top(requested),
        page,
        size);
  }

  // Soma as quantidades de um tipo de movimentação.
  private long sum(List<StockMovement> all, String type) {
    return all.stream()
        .filter(m -> type.equals(m.getType()))
        .mapToLong(StockMovement::getQuantity)
        .sum();
  }

  private static class Stats {
    final Material material;
    long quantity;
    long count;

    Stats(Material m) {
      material = m;
    }

    void add(int n) {
      quantity += n;
      count++;
    }
  }

  // Ordena os materiais por quantidade e limita o resultado.
  private List<TopMaterial> top(Map<Long, Stats> stats) {
    return stats.values().stream()
        .map(
            s ->
                new TopMaterial(
                    ApiMapper.id(s.material), s.material.getName(), s.quantity, s.count))
        .sorted(
            Comparator.comparingLong(TopMaterial::quantity)
                .reversed()
                .thenComparing(TopMaterial::materialName))
        .limit(10)
        .toList();
  }
}
