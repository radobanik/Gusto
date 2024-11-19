package gusto.business.dtos;

public record UnitDto(
        int id,
        String name,
        String baseUnit,
        double quantityBaseUnit
) {
}
