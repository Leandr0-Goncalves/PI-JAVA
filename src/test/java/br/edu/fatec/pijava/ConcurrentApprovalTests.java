package br.edu.fatec.pijava;

import static org.assertj.core.api.Assertions.*;

import br.edu.fatec.pijava.dtos.Requests.*;
import br.edu.fatec.pijava.entities.User;
import br.edu.fatec.pijava.exceptions.ApiException;
import br.edu.fatec.pijava.repositories.*;
import br.edu.fatec.pijava.security.Passwords;
import br.edu.fatec.pijava.services.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Confere que duas aprovações não baixam o mesmo pedido duas vezes.
@SpringBootTest(
    properties =
        "spring.datasource.url=jdbc:h2:mem:concurrency;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000")
@ActiveProfiles("test")
class ConcurrentApprovalTests {
  @Autowired UserRepository users;
  @Autowired MaterialRepository materials;
  @Autowired MaterialLotRepository lots;
  @Autowired StockMovementRepository movements;
  @Autowired MaterialService materialService;
  @Autowired StockService stock;
  @Autowired RequisitionService requisitions;

  @Test
  void simultaneousApprovalDebitsOnlyOnceAcrossRealTransactions() throws Exception {
    var admin = new User();
    admin.setName("Admin concorrência");
    admin.setEmail("concorrencia@teste.test");
    admin.setRole("admin");
    admin.setPasswordHash(Passwords.hash("12345678"));
    users.saveAndFlush(admin);
    var input =
        new MaterialInput(
            "Material concorrente", null, "measure", "kg", BigDecimal.ONE, null, true, 0, null);
    long materialId = materialService.save(input, null, admin).id();
    stock.entry(new Entry(materialId, 10, "C1", LocalDate.now().plusYears(1), null), admin);
    requisitions.create(new NewRequisition(List.of(new Item(materialId, 4))), admin);
    var repositoryRequisitions = requisitions.list(admin, false);
    long requisitionId = Long.parseLong(repositoryRequisitions.getFirst().id());
    // Dispara as duas tentativas ao mesmo tempo.
    var start = new CountDownLatch(1);
    try (var executor = Executors.newFixedThreadPool(2)) {
      Callable<Integer> action =
          () -> {
            start.await();
            try {
              requisitions.review(requisitionId, new Review("approved", null), admin);
              return 200;
            } catch (ApiException exception) {
              return exception.getStatus();
            }
          };
      var first = executor.submit(action);
      var second = executor.submit(action);
      start.countDown();
      assertThat(List.of(first.get(20, TimeUnit.SECONDS), second.get(20, TimeUnit.SECONDS)))
          .containsExactlyInAnyOrder(200, 409);
    }
    assertThat(materials.findById(materialId).orElseThrow().getCurrentStock()).isEqualTo(6);
    assertThat(lots.findForMaterial(materialId).getFirst().getCurrentQuantity()).isEqualTo(6);
    assertThat(movements.findByMaterialIdOrderByCreatedAtDescIdDesc(materialId)).hasSize(2);
  }
}
