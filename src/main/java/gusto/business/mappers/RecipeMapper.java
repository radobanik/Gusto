package gusto.business.mappers;

import gusto.business.models.RecipeDetailModel;
import gusto.business.models.RecipeListModel;
import gusto.persistence.entities.RecipeEntity;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface RecipeMapper {

    RecipeMapper INSTANCE = Mappers.getMapper(RecipeMapper.class);

    RecipeListModel toListModel(RecipeEntity entity);

    RecipeDetailModel toDetailModel(RecipeEntity entity);

    @Mapping(target = "recipeIngredients", ignore = true)
    RecipeEntity toEntity(RecipeDetailModel model);

    List<RecipeListModel> toListModelList(List<RecipeEntity> entities);

    List<RecipeDetailModel> toDetailModelList(List<RecipeEntity> entities);
}
