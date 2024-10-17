package gusto.DAL.entity.enums;

public enum Nutrient {
    CALORIES("Calories"),
    PROTEIN("Protein"),
    FAT("Fat"),
    CARBOHYDRATES("Carbohydrates"),
    FIBER("Fiber"),
    SUGARS("Sugars"),
    VITAMINS("Vitamins"),
    MINERALS("Minerals"),
    SATURATED_FAT("Saturated Fat"),
    TRANS_FAT("Trans Fat"),
    CHOLESTEROL("Cholesterol");

    private final String displayName;

    Nutrient(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}