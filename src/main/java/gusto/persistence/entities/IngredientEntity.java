package gusto.persistence.entities;

import gusto.persistence.entities.interfaces.IEntity;

public record IngredientEntity(int id,
                               String name,
                               int kcal) implements IEntity {


    public IngredientEntity(String name, int kcal) {
        this(IEntity.CREATIONAL_ID, name, kcal);
    }
}
