package gusto.BL.mappers;

import gusto.BL.models.RecipeDetailModel;
import gusto.BL.models.RecipeListModel;
import gusto.DAL.entities.RecipeEntity;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface RecipeMapper {

    RecipeMapper INSTANCE = Mappers.getMapper(RecipeMapper.class);

    @Mapping(target = "instructions", ignore = true)
    @Mapping(target = "ingredients", ignore = true)
    RecipeListModel toListModel(RecipeEntity entity);

    RecipeDetailModel toDetailModel(RecipeEntity entity);

    RecipeEntity toEntity(RecipeDetailModel model);

    List<RecipeListModel> toListModelList(List<RecipeEntity> entities);

    List<RecipeDetailModel> toDetailModelList(List<RecipeEntity> entities);
}
