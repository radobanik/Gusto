package gusto.business.mappers;

import gusto.business.models.UnitModel;
import gusto.persistence.entities.UnitEntity;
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
