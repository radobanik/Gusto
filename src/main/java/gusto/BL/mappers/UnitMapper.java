package gusto.BL.mappers;

import gusto.BL.models.IngredientModel;
import gusto.BL.models.UnitModel;
import gusto.DAL.entity.IngredientEntity;
import gusto.DAL.entity.UnitEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UnitMapper {

    UnitMapper INSTANCE = Mappers.getMapper(UnitMapper.class);

    UnitModel toModel(UnitEntity entity);

    UnitEntity toEntity(UnitModel model);

    List<UnitModel> toModelList(List<UnitEntity> unitEntities);
}
