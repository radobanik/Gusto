package gusto.BL.mappers;

import gusto.BL.models.CategoryModel;
import gusto.BL.models.RecipeListModel;
import gusto.DAL.entity.CategoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface CategoryMapper {

    CategoryMapper INSTANCE = Mappers.getMapper(CategoryMapper.class);

    CategoryModel toModel(CategoryEntity category);

    CategoryEntity toEntity(CategoryModel category);

    List<CategoryModel> toModelList(List<CategoryEntity> categoryEntities);

    List<CategoryEntity> toEntityList(List<CategoryModel> categoryModels);
}
