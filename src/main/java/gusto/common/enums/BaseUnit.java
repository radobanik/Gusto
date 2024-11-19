package gusto.common.enums;

public enum BaseUnit {
    GRAM("g"),
    MILLILITER("ml"),
    PIECES("pcs");

    private final String abbreviation;

    BaseUnit(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    public static BaseUnit fromAbbreviation(String abbreviation) {
        for (BaseUnit unit : BaseUnit.values()) {
            if (unit.getAbbreviation().equalsIgnoreCase(abbreviation)) {
                return unit;
            }
        }
        throw new IllegalArgumentException("No matching unit for abbreviation: " + abbreviation);
    }
}