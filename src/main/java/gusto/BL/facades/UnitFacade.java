package gusto.BL.facades;

import gusto.BL.facades.interfaces.IUnitFacade;
import gusto.BL.mappers.UnitMapper;
import gusto.BL.models.UnitModel;
import gusto.DAL.repository.UnitRepositoryImpl;

import java.util.List;

public class UnitFacade implements IUnitFacade { //extends FacadeBase<UnitModel, UnitModel>

    private final UnitMapper unitMapper;

    private final UnitRepositoryImpl unitRepository;

    public UnitFacade(UnitRepositoryImpl unitRepository) {
        unitMapper = UnitMapper.INSTANCE;
        this.unitRepository = unitRepository;
    }

    @Override
    public void delete(int id) {
        unitRepository.delete(id);
    }

    @Override
    public UnitModel get(int id) {
        //return unitMapper.toModel(unitRepository.getById(id));
        return null;
    }

    @Override
    public List<UnitModel> getAll() {
        return null;
        //return unitMapper.toModelList(unitRepository.getAll());
    }

    @Override
    public UnitModel save(UnitModel model) {
        unitRepository.add(unitMapper.toEntity(model));

        return model; //todo - nutné vraciať model
    }
}
