package br.edu.fatec.pijava.repositories;

import br.edu.fatec.pijava.entities.Requisition;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

// Consulta pedidos e controla o bloqueio durante a revisão.
public interface RequisitionRepository extends JpaRepository<Requisition, Long> {
  List<Requisition> findAllByOrderByCreatedAtAscIdAsc();

  List<Requisition> findByRequesterIdOrderByCreatedAtAscIdAsc(Long id);

  long countByStatus(String status);

  long countByStatusAndRequesterId(String status, Long id);

  // Bloqueia o registro até o fim da transação de alteração.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select r from Requisition r where r.id=:id")
  Optional<Requisition> lockById(@Param("id") Long id);
}
