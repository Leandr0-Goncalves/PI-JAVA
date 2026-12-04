package br.edu.fatec.pijava;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import br.edu.fatec.pijava.entities.*;
import br.edu.fatec.pijava.repositories.*;
import br.edu.fatec.pijava.security.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.*;

// Exercita as rotas reais com dados isolados no H2.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiIntegrationTests {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  @Autowired UserRepository users;
  @Autowired DepartmentRepository departments;
  @Autowired MaterialRepository materials;
  @Autowired MaterialLotRepository lots;
  @Autowired StockMovementRepository movements;
  @Autowired RequisitionRepository requisitions;
  @Autowired AuditLogRepository audit;
  @Autowired LoginThrottle throttle;
  User admin, requester, manager;

  @BeforeEach
  void seed() {
    throttle.success("127.0.0.1");
    var d = new Department();
    d.setName("Setor teste");
    departments.save(d);
    admin = user("admin@teste.test", "admin", null);
    requester = user("pedido@teste.test", "requester", d);
    manager = user("estoque@teste.test", "stock_manager", d);
  }

  private User user(String email, String role, Department dept) {
    var u = new User();
    u.setName(role);
    u.setEmail(email);
    u.setRole(role);
    u.setDepartment(dept);
    u.setPasswordHash(Passwords.hash("12345678"));
    return users.saveAndFlush(u);
  }

  private MockHttpSession login(User u) throws Exception {
    return (MockHttpSession)
        call(
                post("/api/auth/login"),
                null,
                Map.of("email", u.getEmail(), "password", "12345678"),
                200)
            .getRequest()
            .getSession(false);
  }

  private MvcResult call(
      MockHttpServletRequestBuilder method, MockHttpSession session, Object body, int status)
      throws Exception {
    method.header("X-Requested-With", "XMLHttpRequest");
    if (session != null) method.session(session);
    if (body != null) method.contentType("application/json").content(json.writeValueAsString(body));
    return mvc.perform(method).andExpect(status().is(status)).andReturn();
  }

  private JsonNode body(MvcResult r) throws Exception {
    return json.readTree(
        r.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
  }

  private long material(MockHttpSession s, String name, int minimum) throws Exception {
    return body(call(
            post("/api/materials"),
            s,
            Map.of(
                "name",
                name,
                "unit_type",
                "measure",
                "unit",
                "kg",
                "unit_amount",
                1,
                "perishable",
                true,
                "minimum_stock",
                minimum),
            201))
        .path("material")
        .path("id")
        .asLong();
  }

  private void entry(MockHttpSession s, long id, int n, String lot, LocalDate date, int expected)
      throws Exception {
    call(
        post("/api/materials/entries"),
        s,
        Map.of(
            "material_id",
            id,
            "quantity",
            n,
            "lot_number",
            lot,
            "expiration_date",
            date.toString()),
        expected);
  }

  private long request(MockHttpSession s, long id, int n) throws Exception {
    return body(call(
            post("/api/requisitions"),
            s,
            Map.of("items", List.of(Map.of("materialId", id, "quantity", n))),
            201))
        .path("requisition")
        .path("id")
        .asLong();
  }

  private LocalDate future(int days) {
    return LocalDate.now(ZoneId.of("America/Sao_Paulo")).plusDays(days);
  }

  @Test
  void authenticationProtectsDataAndLogoutInvalidatesSession() throws Exception {
    call(get("/api/materials"), null, null, 401);
    call(
        post("/api/auth/login"),
        null,
        Map.of("email", admin.getEmail(), "password", "errada"),
        401);
    var session = login(admin);
    var me = body(call(get("/api/auth/me"), session, null, 200));
    assertThat(me.path("user").path("role").asText()).isEqualTo("admin");
    assertThat(me.toString()).doesNotContain("passwordHash", "password_hash", "pbkdf2");
    call(post("/api/auth/logout"), session, null, 204);
    assertThat(session.isInvalid()).isTrue();
  }

  @Test
  void csrfGuardRejectsMissingHeaderAndForeignOrigin() throws Exception {
    mvc.perform(post("/api/auth/login").contentType("application/json").content("{}"))
        .andExpect(status().isForbidden());
    mvc.perform(
            post("/api/auth/login")
                .header("X-Requested-With", "XMLHttpRequest")
                .header("Origin", "https://estranho.example")
                .contentType("application/json")
                .content("{}"))
        .andExpect(status().isForbidden());
  }

  @Test
  void requesterCannotWriteStockOrAdministerUsers() throws Exception {
    var session = login(requester);
    call(get("/api/users"), session, null, 403);
    call(get("/api/departments"), session, null, 403);
    call(
        post("/api/materials"),
        session,
        Map.of(
            "name",
            "A",
            "unit_type",
            "measure",
            "unit",
            "kg",
            "unit_amount",
            1,
            "perishable",
            true,
            "minimum_stock",
            0),
        403);
    call(get("/api/requisitions/materials"), session, null, 200);
  }

  @Test
  void validatesMaterialAndKeepsCrudAndSoftDelete() throws Exception {
    var session = login(admin);
    call(
        post("/api/materials"),
        session,
        Map.of(
            "name",
            "A",
            "unit_type",
            "measure",
            "unit",
            "kg",
            "perishable",
            true,
            "minimum_stock",
            0),
        400);
    long id = material(session, "Material", 3);
    call(
        put("/api/materials/" + id),
        session,
        Map.of(
            "name",
            "Uniforme",
            "unit_type",
            "size",
            "size",
            "M",
            "perishable",
            false,
            "minimum_stock",
            2),
        200);
    var result = body(call(get("/api/materials/" + id), session, null, 200));
    assertThat(result.path("material").path("size").asText()).isEqualTo("M");
    call(delete("/api/materials/" + id), session, null, 204);
    assertThat(materials.findById(id).orElseThrow().getActive()).isFalse();
    call(get("/api/materials/999999999"), session, null, 404);
  }

  @Test
  void entryMergesMatchingLotAndUpdatesHistoryAtomically() throws Exception {
    var session = login(manager);
    long id = material(session, "Arroz", 10);
    entry(session, id, 5, "L1", future(10), 201);
    entry(session, id, 3, "L1", future(10), 201);
    assertThat(materials.findById(id).orElseThrow().getCurrentStock()).isEqualTo(8);
    assertThat(lots.findForMaterial(id)).hasSize(1);
    assertThat(lots.findForMaterial(id).getFirst().getCurrentQuantity()).isEqualTo(8);
    assertThat(movements.findByMaterialIdOrderByCreatedAtDescIdDesc(id)).hasSize(2);
    assertThat(
            body(call(get("/api/materials/low-stock"), session, null, 200))
                .path("materials")
                .size())
        .isEqualTo(1);
  }

  @Test
  void rejectsExpiredMissingAndFractionalQuantities() throws Exception {
    var session = login(admin);
    long id = material(session, "Validade", 0);
    entry(session, id, 2, "V1", future(-1), 400);
    call(
        post("/api/materials/entries"),
        session,
        Map.of("material_id", id, "quantity", 2, "lot_number", "V1"),
        400);
    call(
        post("/api/materials/entries"),
        session,
        Map.of(
            "material_id",
            id,
            "quantity",
            1.5,
            "lot_number",
            "V1",
            "expiration_date",
            future(5).toString()),
        400);
    assertThat(materials.findById(id).orElseThrow().getCurrentStock()).isZero();
    assertThat(lots.findForMaterial(id)).isEmpty();
  }

  @Test
  void exitConsumesEarliestExpirationBeforeLaterLots() throws Exception {
    var session = login(admin);
    long id = material(session, "Lotes", 0);
    entry(session, id, 5, "Tardio", future(30), 201);
    entry(session, id, 2, "Primeiro", future(10), 201);
    call(
        post("/api/materials/" + id + "/movements"),
        session,
        Map.of("type", "exit", "quantity", 3),
        201);
    var actual = lots.findForMaterial(id);
    assertThat(actual.getFirst().getCurrentQuantity()).isZero();
    assertThat(actual.getLast().getCurrentQuantity()).isEqualTo(4);
    assertThat(materials.findById(id).orElseThrow().getCurrentStock()).isEqualTo(4);
    call(
        post("/api/materials/" + id + "/movements"),
        session,
        Map.of("type", "exit", "quantity", 99),
        409);
    assertThat(materials.findById(id).orElseThrow().getCurrentStock()).isEqualTo(4);
  }

  @Test
  void approvalConsumesStockOnceAndRejectsRepeatedReview() throws Exception {
    var a = login(admin);
    var s = login(requester);
    long id = material(a, "Pedido", 0);
    entry(a, id, 10, "P1", future(10), 201);
    long req = request(s, id, 4);
    call(
        post("/api/requisitions/" + req + "/review"),
        a,
        Map.of("status", "approved", "comment", "Conferido"),
        200);
    assertThat(materials.findById(id).orElseThrow().getCurrentStock()).isEqualTo(6);
    assertThat(lots.findForMaterial(id).getFirst().getCurrentQuantity()).isEqualTo(6);
    call(post("/api/requisitions/" + req + "/review"), a, Map.of("status", "approved"), 409);
    assertThat(movements.findByMaterialIdOrderByCreatedAtDescIdDesc(id)).hasSize(2);
    assertThat(requisitions.findById(req).orElseThrow().getStatus()).isEqualTo("approved");
  }

  @Test
  void insufficientSecondItemRollsBackEntireApproval() throws Exception {
    var a = login(admin);
    long first = material(a, "Primeiro", 0), second = material(a, "Segundo", 0);
    entry(a, first, 10, "A", future(20), 201);
    entry(a, second, 10, "B", future(20), 201);
    var request =
        body(
            call(
                post("/api/requisitions"),
                login(requester),
                Map.of(
                    "items",
                    List.of(
                        Map.of("materialId", first, "quantity", 4),
                        Map.of("materialId", second, "quantity", 4))),
                201));
    long id = request.path("requisition").path("id").asLong();
    call(
        post("/api/materials/" + second + "/movements"),
        a,
        Map.of("type", "exit", "quantity", 8),
        201);
    call(post("/api/requisitions/" + id + "/review"), a, Map.of("status", "approved"), 409);
    assertThat(materials.findById(first).orElseThrow().getCurrentStock()).isEqualTo(10);
    assertThat(requisitions.findById(id).orElseThrow().getStatus()).isEqualTo("pending");
    assertThat(movements.findByMaterialIdOrderByCreatedAtDescIdDesc(first)).hasSize(1);
  }

  @Test
  void rejectionDoesNotChangeStockAndOnlyAdminCanReview() throws Exception {
    var a = login(admin);
    long id = material(a, "Recusa", 0);
    entry(a, id, 10, "R", future(2), 201);
    long req = request(login(requester), id, 3);
    call(
        post("/api/requisitions/" + req + "/review"),
        login(manager),
        Map.of("status", "approved"),
        403);
    call(
        post("/api/requisitions/" + req + "/review"),
        a,
        Map.of("status", "rejected", "comment", "Sem necessidade"),
        200);
    assertThat(materials.findById(id).orElseThrow().getCurrentStock()).isEqualTo(10);
    assertThat(requisitions.findById(req).orElseThrow().getStatus()).isEqualTo("rejected");
  }

  @Test
  void ownRequisitionsAreIsolatedAndDuplicatesAreInvalid() throws Exception {
    var a = login(admin);
    long id = material(a, "Isolado", 0);
    entry(a, id, 10, "I", future(10), 201);
    var mine = login(requester);
    long req = request(mine, id, 2);
    var other = user("outro@teste.test", "requester", requester.getDepartment());
    var otherSession = login(other);
    assertThat(
            body(call(get("/api/requisitions/mine"), otherSession, null, 200))
                .path("requisitions")
                .size())
        .isZero();
    call(get("/api/requisitions/" + req), otherSession, null, 403);
    call(
        post("/api/requisitions"),
        mine,
        Map.of(
            "items",
            List.of(
                Map.of("materialId", id, "quantity", 1), Map.of("materialId", id, "quantity", 1))),
        400);
    var withoutDept = user("semsetor@teste.test", "requester", null);
    call(
        post("/api/requisitions"),
        login(withoutDept),
        Map.of("items", List.of(Map.of("materialId", id, "quantity", 1))),
        409);
    request(a, id, 1); // Administrador pode requisitar sem setor, como no PI atual.
  }

  @Test
  void adminGuardsDuplicatesSelfDeactivationAndRevokesInactiveSessions() throws Exception {
    var a = login(admin);
    var r = login(requester);
    call(
        post("/api/users"),
        a,
        Map.of(
            "name",
            "Duplicado",
            "email",
            admin.getEmail(),
            "role",
            "requester",
            "password",
            "12345678"),
        409);
    call(patch("/api/users/" + admin.getId()), a, Map.of("active", false), 400);
    call(patch("/api/users/" + requester.getId()), a, Map.of("active", false), 200);
    call(get("/api/auth/me"), r, null, 401);
    var userList = body(call(get("/api/users"), a, null, 200));
    assertThat(userList.toString()).doesNotContain("passwordHash", "pbkdf2");
  }

  @Test
  void departmentAssociationCanBeRemovedExplicitlyAndPreservedWhenAbsent() throws Exception {
    var a = login(admin);
    call(patch("/api/users/" + requester.getId()), a, Map.of("name", "Novo nome"), 200);
    assertThat(users.findById(requester.getId()).orElseThrow().getDepartment()).isNotNull();
    var body = new HashMap<String, Object>();
    body.put("departmentId", null);
    call(patch("/api/users/" + requester.getId()), a, body, 200);
    assertThat(users.findById(requester.getId()).orElseThrow().getDepartment()).isNull();
    var d =
        body(
            call(
                post("/api/departments"),
                a,
                Map.of("name", "Novo setor", "description", "Demonstração"),
                201));
    String id = d.path("department").path("id").asText();
    call(get("/api/departments/" + id), a, null, 200);
    call(put("/api/departments/" + id), a, Map.of("name", "Atualizado"), 200);
  }

  @Test
  void historyMatchesMovementsAndDashboardAndProvidesSafeDto() throws Exception {
    var a = login(admin);
    long id = material(a, "Histórico", 4);
    entry(a, id, 5, "H", future(4), 201);
    request(login(requester), id, 2);
    call(
        post("/api/materials/" + id + "/movements"), a, Map.of("type", "exit", "quantity", 2), 201);
    var history =
        body(
            call(
                get("/api/movements")
                    .param("from", Instant.now().minusSeconds(3600).toString())
                    .param("to", Instant.now().plusSeconds(3600).toString())
                    .param("bucket", "day")
                    .param("timeZone", "America/Sao_Paulo"),
                a,
                null,
                200));
    assertThat(history.path("summary").path("entryQuantity").asLong()).isEqualTo(5);
    assertThat(history.path("summary").path("exitQuantity").asLong()).isEqualTo(2);
    assertThat(history.path("topRequested").size()).isEqualTo(1);
    assertThat(history.path("buckets").size()).isEqualTo(1);
    var dashboard = body(call(get("/api/dashboard"), a, null, 200));
    assertThat(dashboard.path("productCount").asLong()).isEqualTo(1);
    assertThat(dashboard.path("lowStockCount").asLong()).isEqualTo(1);
    assertThat(body(call(get("/api/audit"), a, null, 200)).path("events").size()).isGreaterThan(1);
    assertThat(history.toString()).doesNotContain("passwordHash", "requisitions");
    call(
        get("/api/movements")
            .param("from", "ruim")
            .param("to", "ruim")
            .param("bucket", "day")
            .param("timeZone", "UTC"),
        a,
        null,
        400);
  }
}
