package gusto.persistence.entities;

import gusto.common.enums.Nutrient;

import java.util.EnumMap;
import java.util.Map;

public class NutritionalValuesEntity {
    private final Map<Nutrient, Double> nutrientValues;

    public NutritionalValuesEntity() {
        nutrientValues = new EnumMap<>(Nutrient.class);
    }

    public void setNutrientValue(Nutrient nutrient, double value) {
        nutrientValues.put(nutrient, value);
    }

    public Double getNutrientValue(Nutrient nutrient) {
        return nutrientValues.get(nutrient);
    }

    public String getNutrientValues() {
        StringBuilder sb = new StringBuilder();
        for (Nutrient nutrient : Nutrient.values()) {
            Double value = nutrientValues.get(nutrient);
            if (value != null) {
                sb.append(nutrient.getDisplayName())
                        .append(": ")
                        .append(value)
                        .append("\n");
            }
        }
        return sb.toString();
    }
}