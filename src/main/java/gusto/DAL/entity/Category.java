package gusto.DAL.entity;

public class Category {
    private int id;
    private String name;
    private String color;

    public Category(String name, String color) {
        this.name = name;
        this.color = color;
    }

    public Category(int id, String name, String color) {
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