package gusto.business.mappers;

import gusto.business.models.CategoryModel;
import gusto.persistence.entities.CategoryEntity;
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
