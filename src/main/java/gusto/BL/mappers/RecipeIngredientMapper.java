package gusto.BL.mappers;

import gusto.BL.models.RecipeIngredientModel;
import gusto.DAL.entities.RecipeIngredientEntity;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface RecipeIngredientMapper {

    RecipeIngredientMapper INSTANCE = Mappers.getMapper(RecipeIngredientMapper.class);

    @Mapping(target = "recipe.recipeIngredients", ignore = true)
    @Mapping(target = "recipe.categoryId", ignore = true)
    @Mapping(target = "recipe.instructions", ignore = true)
    @Mapping(target = "recipe.lastChange", ignore = true)
    RecipeIngredientEntity toEntity(RecipeIngredientModel model);

    RecipeIngredientModel toModel(RecipeIngredientEntity entity);

    List<RecipeIngredientModel> toModelList(List<RecipeIngredientEntity> recipeIngredientEntities);
}
