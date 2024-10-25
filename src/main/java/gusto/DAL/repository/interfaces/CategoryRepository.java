package gusto.DAL.repository.interfaces;

import gusto.DAL.entities.CategoryEntity;

import java.util.List;

public interface CategoryRepository extends CrudRepository<CategoryEntity> {

    List<CategoryEntity> getByColor(String color);

    List<CategoryEntity> getByName(String name);
}
