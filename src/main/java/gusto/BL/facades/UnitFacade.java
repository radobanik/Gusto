package gusto.BL.facades;

import gusto.BL.facades.interfaces.IUnitFacade;
import gusto.BL.mappers.UnitMapper;
import gusto.BL.models.UnitModel;
import gusto.DAL.database.interfaces.DbContext;
import gusto.DAL.repository.UnitRepositoryImpl;

import java.util.List;

public class UnitFacade implements IUnitFacade { //extends FacadeBase<UnitModel, UnitModel>

    private final UnitMapper unit_mappper;

    private final UnitRepositoryImpl unit_repository;
    private final DbContext dbContext;

    public UnitFacade(DbContext dbContext) {
        this.dbContext = dbContext;
        unit_mappper = UnitMapper.INSTANCE;
        unit_repository = new UnitRepositoryImpl(dbContext);
    }

    @Override
    public void delete(int id) {
        unit_repository.delete(id);
    }

    @Override
    public UnitModel get(int id) {
        return unit_mappper.toModel(unit_repository.getById(id));
    }

    @Override
    public List<UnitModel> getAll() {
        return unit_mappper.toModelList(unit_repository.getAll());
    }

    @Override
    public UnitModel save(UnitModel model) {
        unit_repository.add(unit_mappper.toEntity(model));

        return model; //todo - nutné vraciať model
    }
}
