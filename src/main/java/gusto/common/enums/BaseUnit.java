package gusto.common.enums;

public enum BaseUnit {
    GRAM("g"),
    MILLILITER("ml"),
    PIECES("pcs");

    private final String abbreviation;

    BaseUnit(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public static BaseUnit fromAbbreviation(String abbreviation) {
        for (BaseUnit unit : BaseUnit.values()) {
            if (unit.getAbbreviation().equalsIgnoreCase(abbreviation)) {
                return unit;
            }
        }
        throw new IllegalArgumentException("No matching unit for abbreviation: " + abbreviation);
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    public String capitalizedName() {
        return this.name().substring(0, 1).toUpperCase() + this.name().substring(1).toLowerCase();
    }
}