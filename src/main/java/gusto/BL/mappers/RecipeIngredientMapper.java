package gusto.BL.mappers;

import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.RecipeIngredientModel;
import gusto.BL.models.RecipeListModel;
import gusto.BL.models.UnitModel;
import gusto.DAL.entity.RecipeEntity;
import gusto.DAL.entity.RecipeIngredientEntity;
import gusto.DAL.entity.UnitEntity;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface RecipeIngredientMapper {

    RecipeIngredientMapper INSTANCE = Mappers.getMapper(RecipeIngredientMapper.class);

    RecipeIngredientEntity toEntity(RecipeIngredientModel model);

    RecipeIngredientModel toModel(RecipeIngredientEntity entity);

    List<RecipeIngredientModel> toModelList(List<RecipeIngredientEntity> recipeIngredientEntities);
}
