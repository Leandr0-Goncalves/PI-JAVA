package br.edu.fatec.pijava.repositories;

import br.edu.fatec.pijava.entities.Material;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

// Consulta e persiste materiais com Spring Data JPA.
public interface MaterialRepository extends JpaRepository<Material, Long> {
  List<Material> findAllByOrderByNameAscIdAsc();

  // Bloqueia o registro até o fim da transação de alteração.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select m from Material m where m.id=:id")
  Optional<Material> lockById(@Param("id") Long id);
}
