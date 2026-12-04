package br.edu.fatec.pijava.repositories;

import br.edu.fatec.pijava.entities.StockMovement;
import java.time.Instant;
import java.util.*;
import org.springframework.data.jpa.repository.*;

// Consulta o histórico de entradas e saídas.
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
  List<StockMovement> findByMaterialIdOrderByCreatedAtDescIdDesc(Long id);

  List<StockMovement> findTop6ByOrderByCreatedAtDescIdDesc();

  List<StockMovement> findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDescIdDesc(
      Instant from, Instant to);
}
