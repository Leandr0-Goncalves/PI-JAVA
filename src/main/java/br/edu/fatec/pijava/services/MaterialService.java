package br.edu.fatec.pijava.services;

import br.edu.fatec.pijava.dtos.Requests.MaterialInput;
import br.edu.fatec.pijava.dtos.Responses.*;
import br.edu.fatec.pijava.entities.*;
import br.edu.fatec.pijava.exceptions.ApiException;
import br.edu.fatec.pijava.mappers.ApiMapper;
import br.edu.fatec.pijava.repositories.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Aplica as regras do cadastro de materiais.
@Service
@Transactional
public class MaterialService {
  private final MaterialRepository repository;
  private final MaterialLotRepository lots;
  private final AuditService audit;

  public MaterialService(
      MaterialRepository repository, MaterialLotRepository lots, AuditService audit) {
    this.repository = repository;
    this.lots = lots;
    this.audit = audit;
  }

  @Transactional(readOnly = true)
  // Consulta os materiais e converte cada entidade para DTO.
  public List<MaterialView> findAll() {
    return repository.findAllByOrderByNameAscIdAsc().stream().map(ApiMapper::material).toList();
  }

  @Transactional(readOnly = true)
  // Retorna o material solicitado ou informa que ele não existe.
  public MaterialView findById(Long id) {
    return ApiMapper.material(find(id));
  }

  // Localiza a entidade usada pelas regras de negócio.
  public Material find(Long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> ApiException.missing("Material não encontrado."));
  }

  // Bloqueia o material durante uma alteração de estoque.
  public Material locked(Long id) {
    return repository
        .lockById(id)
        .orElseThrow(() -> ApiException.missing("Material não encontrado."));
  }

  @Transactional(readOnly = true)
  // Confere o material antes de consultar seus lotes.
  public List<LotView> lots(Long id) {
    find(id);
    return lots.findForMaterial(id).stream().map(ApiMapper::lot).toList();
  }

  @Transactional(readOnly = true)
  // Oferece apenas materiais ativos para novas requisições.
  public List<AvailableMaterial> available() {
    return repository.findAllByOrderByNameAscIdAsc().stream()
        .filter(Material::getActive)
        .map(ApiMapper::available)
        .toList();
  }

  @Transactional(readOnly = true)
  // Seleciona materiais ativos com saldo igual ou inferior ao mínimo.
  public List<LowStock> lowStock() {
    return repository.findAllByOrderByNameAscIdAsc().stream()
        .filter(
            m ->
                m.getActive()
                    && m.getMinimumStock() > 0
                    && m.getCurrentStock() <= m.getMinimumStock())
        .map(ApiMapper::lowStock)
        .sorted(
            Comparator.comparingInt(LowStock::missingQuantity)
                .reversed()
                .thenComparing(LowStock::name))
        .toList();
  }

  // Valida, salva o cadastro e registra a ação na auditoria.
  public MaterialView save(MaterialInput input, Long id, User actor) {
    validate(input);
    var m = id == null ? new Material() : locked(id);
    ApiMapper.copy(input, m);
    repository.saveAndFlush(m);
    audit.record(
        actor,
        id == null ? "materials.create" : "materials.update",
        "material",
        m.getId(),
        Map.of("name", m.getName()));
    return ApiMapper.material(m);
  }

  // Faz a exclusão lógica para preservar os vínculos existentes.
  public void delete(Long id, User actor) {
    var m = locked(id);
    m.setActive(false);
    audit.record(actor, "materials.deactivate", "material", id, Map.of());
  }

  // Confere a medida, o conteúdo ou o tamanho do material.
  private void validate(MaterialInput input) {
    if (input.name().isBlank()) throw ApiException.invalid("Informe o nome do material.");
    if ("measure".equals(input.unitType())
        && (input.unit() == null
            || !Set.of("kg", "g", "L", "ml").contains(input.unit())
            || input.unitAmount() == null
            || input.unitAmount().signum() <= 0))
      throw ApiException.invalid("Informe uma unidade de medida e um conteúdo válidos.");
    if ("size".equals(input.unitType())
        && (input.size() == null
            || !Set.of("P", "M", "G", "GG", "XG", "XXG").contains(input.size())))
      throw ApiException.invalid("Selecione um tamanho válido.");
  }
}
