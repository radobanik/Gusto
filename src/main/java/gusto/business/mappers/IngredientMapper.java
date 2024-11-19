package gusto.business.mappers;

import gusto.business.models.IngredientModel;
import gusto.persistence.entities.IngredientEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface IngredientMapper {

    IngredientMapper INSTANCE = Mappers.getMapper(IngredientMapper.class);

    IngredientModel toModel(IngredientEntity entity);

    IngredientEntity toEntity(IngredientModel model);

    List<IngredientModel> toModelList(List<IngredientEntity> ingredientEntities);

    List<IngredientEntity> toEntityList(List<IngredientModel> ingredientModels);
}
