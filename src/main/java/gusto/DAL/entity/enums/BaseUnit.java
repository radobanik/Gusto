package gusto.DAL.entity.enums;

public enum BaseUnit {
    GRAM("g"),
    MILLILITER("ml");

    private String abbreviation;

    BaseUnit(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public String getAbbreviation() {
        return abbreviation;
    }
}