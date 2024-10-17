package gusto.DAL.repository.interfaces;

import gusto.DAL.entity.Category;

import java.util.List;

public interface CategoryRepository extends CrudRepository<Category> {

    List<Category> getByColor(String color);
    List<Category> getByName(String name);
}
