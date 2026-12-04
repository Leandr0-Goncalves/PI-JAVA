package br.edu.fatec.pijava.repositories;

import br.edu.fatec.pijava.entities.MaterialLot;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

// Consulta os lotes de um material em ordem de validade.
public interface MaterialLotRepository extends JpaRepository<MaterialLot, Long> {
  // Prioriza os vencimentos mais próximos e deixa lotes sem validade por último.
  @Query(
      "select l from MaterialLot l where l.material.id=:id order by case when l.expirationDate is"
          + " null then 1 else 0 end, l.expirationDate, l.id")
  List<MaterialLot> findForMaterial(@Param("id") Long id);
}
