package br.edu.fatec.pijava.repositories;

import br.edu.fatec.pijava.entities.AuditLog;
import java.util.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

// Consulta os registros de auditoria por ordem de data.
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
  List<AuditLog> findAllByOrderByCreatedAtDescIdDesc(Pageable page);
}
