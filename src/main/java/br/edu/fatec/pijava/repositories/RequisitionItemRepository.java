package br.edu.fatec.pijava.repositories;

import br.edu.fatec.pijava.entities.RequisitionItem;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface RequisitionItemRepository extends JpaRepository<RequisitionItem, Long> {}
