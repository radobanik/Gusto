package gusto.persistence.entities;

import gusto.persistence.entities.interfaces.IEntity;

public record CategoryEntity(int id,
                             String name,
                             String color) implements IEntity {

    public CategoryEntity(String name, String color) {
        this(IEntity.CREATIONAL_ID, name, color);
    }
}
