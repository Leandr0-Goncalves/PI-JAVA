package br.edu.fatec.pijava.services;

import br.edu.fatec.pijava.dtos.Requests.*;
import br.edu.fatec.pijava.dtos.Responses.*;
import br.edu.fatec.pijava.entities.*;
import br.edu.fatec.pijava.exceptions.ApiException;
import br.edu.fatec.pijava.mappers.ApiMapper;
import br.edu.fatec.pijava.repositories.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Atualiza saldo, lotes e movimentos na mesma transação.
@Service
@Transactional
public class StockService {
  private final MaterialService materials;
  private final MaterialLotRepository lots;
  private final StockMovementRepository movements;
  private final AuditService audit;

  public StockService(
      MaterialService materials,
      MaterialLotRepository lots,
      StockMovementRepository movements,
      AuditService audit) {
    this.materials = materials;
    this.lots = lots;
    this.movements = movements;
    this.audit = audit;
  }

  // Soma a entrada ao lote e ao saldo total do material.
  public Map<String, Object> entry(Entry input, User actor) {
    var m = materials.locked(input.materialId());
    if (!m.getActive()) throw ApiException.missing("Material não encontrado ou inativo.");
    if (m.getPerishable() && input.expirationDate() == null)
      throw ApiException.invalid("Informe a data de validade deste material.");
    if (input.expirationDate() != null
        && input.expirationDate().isBefore(LocalDate.now(ZoneId.of("America/Sao_Paulo"))))
      throw ApiException.invalid("A validade não pode ser uma data passada.");
    // Reutiliza o lote quando material, número e validade coincidem.
    String number = input.lotNumber().trim();
    var lot =
        lots.findForMaterial(m.getId()).stream()
            .filter(
                l ->
                    l.getLotNumber().equals(number)
                        && Objects.equals(l.getExpirationDate(), input.expirationDate()))
            .findFirst()
            .orElseGet(
                () -> {
                  var l = new MaterialLot();
                  l.setMaterial(m);
                  l.setLotNumber(number);
                  l.setExpirationDate(input.expirationDate());
                  return l;
                });
    // Impede que a soma ultrapasse o limite de um número inteiro.
    try {
      lot.setCurrentQuantity(Math.addExact(lot.getCurrentQuantity(), input.quantity()));
      m.setCurrentStock(Math.addExact(m.getCurrentStock(), input.quantity()));
    } catch (ArithmeticException e) {
      throw ApiException.invalid("Quantidade acima do limite permitido.");
    }
    lots.save(lot);
    var movement =
        record(m, actor, lot, "entry", input.quantity(), ApiMapper.text(input.notes()), null);
    audit.record(
        actor,
        "stock.entry_with_lot",
        "material",
        m.getId(),
        Map.of("quantity", input.quantity(), "lot_number", number));
    return Map.of("movement", ApiMapper.movement(movement), "material", ApiMapper.material(m));
  }

  // Registra a saída manual e devolve o saldo atualizado.
  public Map<String, Object> exit(Long id, Movement input, User actor) {
    if (!"exit".equals(input.type()))
      throw ApiException.invalid(
          "Registre entradas por /api/materials/entries para informar lote e validade.");
    var m = materials.locked(id);
    var consumed = consume(m, input.quantity(), actor, ApiMapper.text(input.notes()), null);
    audit.record(actor, "stock.exit", "material", id, Map.of("quantity", input.quantity()));
    return Map.of(
        "movement", consumed.getFirst(), "movements", consumed, "material", ApiMapper.material(m));
  }

  // O chamador deve bloquear o material. A transação cobre saldo, lotes, movimentos e decisão.
  public List<MovementView> consume(
      Material m, int quantity, User actor, String notes, Requisition requisition) {
    if (!m.getActive() || quantity > m.getCurrentStock())
      throw ApiException.conflict("Estoque insuficiente ou material inativo: " + m.getName() + ".");
    int remaining = quantity;
    var consumed = new ArrayList<MovementView>();
    for (var lot : lots.findForMaterial(m.getId())) {
      if (remaining == 0) break;
      int take = Math.min(remaining, lot.getCurrentQuantity());
      if (take <= 0) continue;
      lot.setCurrentQuantity(lot.getCurrentQuantity() - take);
      remaining -= take;
      consumed.add(ApiMapper.movement(record(m, actor, lot, "exit", take, notes, requisition)));
    }
    // Compatibilidade com saldos antigos sem lotes, como no PI original.
    if (remaining > 0)
      consumed.add(
          ApiMapper.movement(record(m, actor, null, "exit", remaining, notes, requisition)));
    // Desconta do total a mesma quantidade retirada dos lotes.
    m.setCurrentStock(m.getCurrentStock() - quantity);
    return consumed;
  }

  // Salva o movimento com usuário, material e lote.
  private StockMovement record(
      Material m, User u, MaterialLot lot, String type, int quantity, String notes, Requisition r) {
    var movement = new StockMovement();
    movement.setMaterial(m);
    movement.setUser(u);
    movement.setLot(lot);
    movement.setType(type);
    movement.setQuantity(quantity);
    movement.setNotes(notes);
    movement.setRequisition(r);
    return movements.saveAndFlush(movement);
  }

  @Transactional(readOnly = true)
  // Consulta o histórico do material e devolve DTOs.
  public List<MovementView> history(Long id) {
    materials.find(id);
    return movements.findByMaterialIdOrderByCreatedAtDescIdDesc(id).stream()
        .map(ApiMapper::movement)
        .toList();
  }
}
