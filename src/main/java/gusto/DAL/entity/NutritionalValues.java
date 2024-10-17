package gusto.DAL.entity;


import gusto.DAL.entity.enums.Nutrient;

import java.util.EnumMap;
import java.util.Map;

public class NutritionalValues {
    private final Map<Nutrient, Double> nutrientValues;

    public NutritionalValues() {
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