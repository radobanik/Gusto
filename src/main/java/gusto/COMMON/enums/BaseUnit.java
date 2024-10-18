package gusto.COMMON.enums;

public enum BaseUnit {
    GRAM("g"),
    MILLILITER("ml");

    private final String abbreviation;

    BaseUnit(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public String getAbbreviation() {
        return abbreviation;
    }
}