package br.edu.fatec.pijava.repositories;

import br.edu.fatec.pijava.entities.Department;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

// Consulta e persiste os setores cadastrados.
public interface DepartmentRepository extends JpaRepository<Department, Long> {
  boolean existsByNameIgnoreCase(String name);

  List<Department> findAllByOrderByNameAscIdAsc();

  // Bloqueia o registro até o fim da transação de alteração.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select d from Department d where d.id=:id")
  Optional<Department> lockById(@Param("id") Long id);
}
