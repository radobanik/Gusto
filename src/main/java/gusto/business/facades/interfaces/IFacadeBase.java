package gusto.business.facades.interfaces;

import com.github.sviperll.result4j.Result;
import gusto.business.models.interfaces.IModel;

import java.util.List;

public interface IFacadeBase<TListModel extends IModel, TDetailModel extends IModel> {

    Result<Void, String> delete(int id);

    Result<TDetailModel, String> get(int id);

    Result<List<TListModel>, String> getAll();

    Result<TDetailModel, List<String>> save(TDetailModel model);

    Result<TDetailModel, List<String>> update(TDetailModel model);
}
