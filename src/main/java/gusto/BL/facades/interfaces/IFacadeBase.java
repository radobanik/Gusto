package gusto.BL.facades.interfaces;

import gusto.BL.models.interfaces.IModel;

import java.util.List;

public interface IFacadeBase<TListModel extends IModel, TDetailModel extends IModel> {

    void delete(int id);

    TDetailModel get(int id);

    List<TListModel> getAll();

    TDetailModel save(TDetailModel model);
}
