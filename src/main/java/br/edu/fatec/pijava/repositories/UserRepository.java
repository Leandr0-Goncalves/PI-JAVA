package br.edu.fatec.pijava.repositories;

import br.edu.fatec.pijava.entities.User;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface UserRepository extends JpaRepository<User, Long> {
  @EntityGraph(attributePaths = "department")
  Optional<User> findByEmailIgnoreCase(String email);

  @Override
  @EntityGraph(attributePaths = "department")
  Optional<User> findById(Long id);

  boolean existsByEmailIgnoreCase(String email);

  @EntityGraph(attributePaths = "department")
  List<User> findAllByOrderByNameAscIdAsc();

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select u from User u order by u.id")
  List<User> lockAllUsers();
}
