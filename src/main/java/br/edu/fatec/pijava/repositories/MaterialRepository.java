package br.edu.fatec.pijava.repositories;

import br.edu.fatec.pijava.entities.Material;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface MaterialRepository extends JpaRepository<Material, Long> {
  List<Material> findAllByOrderByNameAscIdAsc();

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select m from Material m where m.id=:id")
  Optional<Material> lockById(@Param("id") Long id);
}
