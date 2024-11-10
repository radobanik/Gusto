package gusto.BL.dtos;

public record UnitDto(
        int id,
        String name,
        String baseUnit,
        double quantityBaseUnit,
        boolean isBase
) { }
