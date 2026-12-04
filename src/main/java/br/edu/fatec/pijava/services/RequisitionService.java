package br.edu.fatec.pijava.services;

import br.edu.fatec.pijava.dtos.Requests.*;
import br.edu.fatec.pijava.dtos.Responses.*;
import br.edu.fatec.pijava.entities.*;
import br.edu.fatec.pijava.exceptions.ApiException;
import br.edu.fatec.pijava.mappers.ApiMapper;
import br.edu.fatec.pijava.repositories.*;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Valida os pedidos e controla sua aprovação ou recusa.
@Service
@Transactional
public class RequisitionService {
  private final RequisitionRepository repository;
  private final UserRepository users;
  private final DepartmentRepository departments;
  private final MaterialService materials;
  private final StockService stock;
  private final AuditService audit;

  public RequisitionService(
      RequisitionRepository repository,
      UserRepository users,
      DepartmentRepository departments,
      MaterialService materials,
      StockService stock,
      AuditService audit) {
    this.repository = repository;
    this.users = users;
    this.departments = departments;
    this.materials = materials;
    this.stock = stock;
    this.audit = audit;
  }

  @Transactional(readOnly = true)
  // Escolhe a consulta geral ou apenas os pedidos do solicitante.
  public List<RequisitionView> list(User actor, boolean mine) {
    return (mine
            ? repository.findByRequesterIdOrderByCreatedAtAscIdAsc(actor.getId())
            : repository.findAllByOrderByCreatedAtAscIdAsc())
        .stream().map(ApiMapper::requisition).toList();
  }

  @Transactional(readOnly = true)
  // Conta os pedidos pendentes de acordo com o perfil.
  public long pending(User actor) {
    return "requester".equals(actor.getRole())
        ? repository.countByStatusAndRequesterId("pending", actor.getId())
        : repository.countByStatus("pending");
  }

  @Transactional(readOnly = true)
  // Impede que um solicitante consulte o pedido de outro usuário.
  public RequisitionView find(Long id, User actor) {
    var r =
        repository
            .findById(id)
            .orElseThrow(() -> ApiException.missing("Requisição não encontrada."));
    if ("requester".equals(actor.getRole()) && !r.getRequester().getId().equals(actor.getId()))
      throw new ApiException(403, "Você só pode consultar suas próprias requisições.");
    return ApiMapper.requisition(r);
  }

  // Associa solicitante, setor e materiais sem baixar o estoque.
  public Map<String, Object> create(NewRequisition input, User actor) {
    var owner =
        users
            .findById(actor.getId())
            .orElseThrow(() -> ApiException.missing("Usuário não encontrado."));
    Department dept = owner.getDepartment();
    if (dept != null) dept = departments.lockById(dept.getId()).orElse(null);
    if (!"admin".equals(actor.getRole()) && (dept == null || !dept.getActive()))
      throw ApiException.conflict(
          "Seu usuário precisa estar vinculado a um setor ativo para criar uma requisição.");
    // Ordena os materiais e rejeita itens repetidos.
    var sorted = input.items().stream().sorted(Comparator.comparing(Item::materialId)).toList();
    if (sorted.stream().map(Item::materialId).distinct().count() != sorted.size())
      throw ApiException.invalid("Cada produto pode aparecer apenas uma vez na requisição.");
    var r = new Requisition();
    r.setRequester(owner);
    r.setDepartment(dept);
    var availability = new ArrayList<Availability>();
    for (var item : sorted) {
      var m = materials.locked(item.materialId());
      if (!m.getActive()) throw ApiException.invalid("Um ou mais produtos estão inativos.");
      if (item.quantity() > m.getCurrentStock())
        throw ApiException.conflict("A quantidade solicitada excede o estoque disponível.");
      var ri = new RequisitionItem();
      ri.setRequisition(r);
      ri.setMaterial(m);
      ri.setQuantity(item.quantity());
      r.getItems().add(ri);
      availability.add(
          new Availability(
              ApiMapper.id(m),
              m.getName(),
              ApiMapper.unit(m),
              item.quantity(),
              m.getCurrentStock()));
    }
    // Salva a requisição e seus itens pela associação JPA.
    repository.saveAndFlush(r);
    audit.record(
        actor, "requisitions.create", "requisition", r.getId(), Map.of("itemCount", sorted.size()));
    return Map.of("requisition", ApiMapper.requisition(r), "availability", availability);
  }

  // Confere a decisão e realiza a aprovação integral do pedido.
  public Map<String, String> review(Long id, Review input, User actor) {
    var r =
        repository
            .lockById(id)
            .orElseThrow(() -> ApiException.missing("Requisição não encontrada."));
    if (!"pending".equals(r.getStatus()))
      throw ApiException.conflict("Esta requisição já foi revisada.");
    if ("approved".equals(input.status())) {
      // Ordem única de bloqueios evita impasses entre requisições com vários produtos.
      var sorted =
          r.getItems().stream().sorted(Comparator.comparing(i -> i.getMaterial().getId())).toList();
      // Confere todos os saldos antes de iniciar qualquer baixa.
      var locked = new LinkedHashMap<Long, Material>();
      for (var i : sorted) {
        var m = materials.locked(i.getMaterial().getId());
        if (!m.getActive() || m.getCurrentStock() < i.getQuantity())
          throw ApiException.conflict(
              "Estoque insuficiente ou material inativo: " + m.getName() + ".");
        locked.put(m.getId(), m);
      }
      for (var i : sorted)
        stock.consume(
            locked.get(i.getMaterial().getId()),
            i.getQuantity(),
            actor,
            "Requisição #"
                + id
                + " aprovada"
                + (ApiMapper.text(input.comment()) == null ? "" : ": " + input.comment().trim()),
            r);
    }
    // Registra a decisão e o administrador responsável.
    r.setStatus(input.status());
    r.setNotes(ApiMapper.text(input.comment()));
    r.setReviewedBy(actor);
    r.setReviewedAt(Instant.now());
    audit.record(actor, "requisitions." + input.status(), "requisition", id, Map.of());
    return Map.of("id", id.toString(), "status", input.status());
  }
}
