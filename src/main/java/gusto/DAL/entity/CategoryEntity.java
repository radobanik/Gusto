package gusto.DAL.entity;

public class CategoryEntity {
    private int id;
    private String name;
    private String color;

    public CategoryEntity(String name, String color) {
        this.name = name;
        this.color = color;
    }

    public CategoryEntity(int id, String name, String color) {
        this.id = id;
        this.name = name;
        this.color = color;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getColor() {
        return color;
    }

    public void setName(String newName) {
        name = newName;
    }

    public void setColor(String newColor) {
        color = newColor;
    }
}