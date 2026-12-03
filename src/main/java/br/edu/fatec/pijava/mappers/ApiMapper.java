package br.edu.fatec.pijava.mappers;

import br.edu.fatec.pijava.dtos.Requests.MaterialInput;
import br.edu.fatec.pijava.dtos.Responses.*;
import br.edu.fatec.pijava.entities.*;

public final class ApiMapper {
  private ApiMapper() {}

  public static String id(BaseEntity e) {
    return e == null ? null : String.valueOf(e.getId());
  }

  public static String text(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }

  public static String unit(Material m) {
    return "size".equals(m.getUnitType()) ? m.getSize() : m.getUnit();
  }

  public static UserView user(User u) {
    return new UserView(
        id(u),
        u.getName(),
        u.getEmail(),
        u.getRole(),
        u.getActive(),
        id(u.getDepartment()),
        u.getCreatedAt(),
        u.getUpdatedAt());
  }

  public static DepartmentView department(Department d) {
    return new DepartmentView(
        id(d), d.getName(), d.getDescription(), d.getActive(), d.getCreatedAt());
  }

  public static MaterialView material(Material m) {
    return new MaterialView(
        m.getId(),
        m.getName(),
        m.getDescription(),
        m.getUnitType(),
        m.getUnit(),
        m.getUnitAmount(),
        m.getSize(),
        m.getPerishable(),
        m.getCurrentStock(),
        m.getMinimumStock(),
        m.getActive(),
        m.getCreatedAt(),
        m.getUpdatedAt());
  }

  public static void copy(MaterialInput input, Material m) {
    m.setName(input.name().trim());
    m.setDescription(text(input.description()));
    m.setUnitType(input.unitType());
    m.setUnit("measure".equals(input.unitType()) ? input.unit() : null);
    m.setUnitAmount("measure".equals(input.unitType()) ? input.unitAmount() : null);
    m.setSize("size".equals(input.unitType()) ? input.size() : null);
    m.setPerishable(input.perishable());
    m.setMinimumStock(input.minimumStock());
    if (input.active() != null) m.setActive(input.active());
  }

  public static LotView lot(MaterialLot l) {
    return new LotView(
        l.getId(),
        l.getMaterial().getId(),
        l.getLotNumber(),
        l.getExpirationDate(),
        l.getCurrentQuantity());
  }

  public static LowStock lowStock(Material m) {
    return new LowStock(
        id(m),
        m.getName(),
        unit(m),
        m.getCurrentStock(),
        m.getMinimumStock(),
        m.getMinimumStock() - m.getCurrentStock());
  }

  public static AvailableMaterial available(Material m) {
    return new AvailableMaterial(id(m), m.getName(), unit(m), m.getCurrentStock());
  }

  public static MovementView movement(StockMovement s) {
    return new MovementView(
        id(s),
        s.getMaterial().getId(),
        s.getUser().getId(),
        s.getMaterial().getName(),
        s.getUser().getName(),
        s.getType(),
        s.getQuantity(),
        s.getNotes(),
        s.getLot() == null ? null : s.getLot().getId(),
        s.getCreatedAt());
  }

  public static RequisitionView requisition(Requisition r) {
    var items =
        r.getItems().stream()
            .map(
                i ->
                    new RequisitionItemView(
                        id(i.getMaterial()),
                        i.getMaterial().getName(),
                        unit(i.getMaterial()),
                        i.getQuantity()))
            .toList();
    return new RequisitionView(
        id(r),
        r.getStatus(),
        r.getNotes(),
        r.getCreatedAt(),
        r.getRequester().getName(),
        r.getDepartment() == null ? "Sem setor" : r.getDepartment().getName(),
        items);
  }
}
