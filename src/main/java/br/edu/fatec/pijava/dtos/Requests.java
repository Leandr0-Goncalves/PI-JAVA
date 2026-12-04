package br.edu.fatec.pijava.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Define os dados de entrada e suas regras de validação.
public final class Requests {
  private Requests() {}

  // Recebe as credenciais informadas no login.
  public record Login(
      @NotBlank @Email @Size(max = 254) String email, @NotBlank @Size(max = 200) String password) {}

  // Valida os campos enviados para cadastrar ou editar um material.
  public record MaterialInput(
      @NotBlank(message = "Informe o nome do material.") @Size(max = 160) String name,
      @Size(max = 2000) String description,
      @JsonProperty("unit_type") @NotNull @Pattern(regexp = "measure|size") String unitType,
      @Size(max = 10) String unit,
      @JsonProperty("unit_amount") @Positive @Digits(integer = 12, fraction = 4)
          BigDecimal unitAmount,
      @Size(max = 4) String size,
      @NotNull Boolean perishable,
      @JsonProperty("minimum_stock") @NotNull @Min(0) Integer minimumStock,
      Boolean active) {}

  // Recebe a entrada com material, quantidade e lote.
  public record Entry(
      @JsonProperty("material_id") @NotNull @Positive Long materialId,
      @NotNull @Positive Integer quantity,
      @JsonProperty("lot_number") @NotBlank @Size(max = 100) String lotNumber,
      @JsonProperty("expiration_date") LocalDate expirationDate,
      @Size(max = 2000) String notes) {}

  // Recebe o tipo e a quantidade da movimentação manual.
  public record Movement(
      @NotNull @Pattern(regexp = "entry|exit") String type,
      @NotNull @Positive Integer quantity,
      @Size(max = 2000) String notes) {}

  // Valida cada material e sua quantidade solicitada.
  public record Item(@NotNull @Positive Long materialId, @NotNull @Positive Integer quantity) {}

  // Exige de um a cem itens válidos no pedido.
  public record NewRequisition(
      @NotNull @Size(min = 1, max = 100) List<@NotNull @Valid Item> items) {}

  // Aceita apenas aprovação ou recusa da requisição.
  public record Review(
      @NotNull @Pattern(regexp = "approved|rejected") String status,
      @Size(max = 2000) String comment) {}

  // Recebe os dados obrigatórios do novo setor.
  public record DepartmentInput(
      @NotBlank @Size(max = 50) String name, @Size(max = 255) String description, Boolean active) {}

  // Valida somente os campos enviados para alterar o setor.
  public record DepartmentPatch(
      @Size(min = 1, max = 50) String name, @Size(max = 255) String description, Boolean active) {}

  // Exige nome, e-mail, perfil e senha para a nova conta.
  public record NewUser(
      @NotBlank @Size(max = 160) String name,
      @NotBlank @Email @Size(max = 254) String email,
      @NotNull @Pattern(regexp = "admin|stock_manager|requester") String role,
      @NotBlank @Size(min = 8, max = 200) String password,
      @Positive Long departmentId,
      Boolean active) {}

  // O controller distingue manter setor de remover uma associação (null).
  // Recebe as alterações opcionais da conta.
  public record UserPatch(
      @Size(min = 1, max = 160) String name,
      @Email @Size(max = 254) String email,
      @Pattern(regexp = "admin|stock_manager|requester") String role,
      @Size(min = 8, max = 200) String password,
      @Positive Long departmentId,
      Boolean active) {}
}
