package br.edu.fatec.pijava.services;

import br.edu.fatec.pijava.dtos.Responses.AuditView;
import br.edu.fatec.pijava.entities.*;
import br.edu.fatec.pijava.mappers.ApiMapper;
import br.edu.fatec.pijava.repositories.*;
import java.util.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@Transactional
public class AuditService {
  private final AuditLogRepository repository;
  private final ObjectMapper json;

  public AuditService(AuditLogRepository repository, ObjectMapper json) {
    this.repository = repository;
    this.json = json;
  }

  public void record(User actor, String action, String type, Object id, Map<String, ?> details) {
    var log = new AuditLog();
    log.setActor(actor);
    log.setAction(action);
    log.setTargetType(type);
    log.setTargetId(id == null ? null : id.toString());
    log.setDetails(json.writeValueAsString(details));
    repository.save(log);
  }

  @Transactional(readOnly = true)
  public List<AuditView> list(int limit) {
    return repository
        .findAllByOrderByCreatedAtDescIdDesc(PageRequest.of(0, Math.clamp(limit, 1, 250)))
        .stream()
        .map(
            a ->
                new AuditView(
                    ApiMapper.id(a),
                    ApiMapper.id(a.getActor()),
                    a.getActor() == null ? null : a.getActor().getName(),
                    a.getAction(),
                    a.getTargetType(),
                    a.getTargetId(),
                    json.readTree(a.getDetails()),
                    a.getCreatedAt()))
        .toList();
  }
}
