package gusto.BL.facades;

import gusto.BL.facades.interfaces.IFacadeBase;
import gusto.BL.models.interfaces.IModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

//TODO - pouzije sa neskor
public abstract class FacadeBase<TListModel extends IModel, TDetailModel extends IModel>
        implements IFacadeBase<TListModel, TDetailModel> {

    protected List<TListModel> modelsList = new ArrayList<>();

    @Override
    public void delete(int id) {

        modelsList.removeIf(model -> model.id() == id);
    }

    @Override
    public List<TListModel> getAll() {
        // Return a copy of the models list
        return new ArrayList<>(modelsList);
    }

    @Override
    public TDetailModel get(int id) {
        // Find the model with the specified ID
        Optional<TDetailModel> model = modelsList.stream()
                .filter(m -> m.id() == id)
                .map(m -> (TDetailModel) m)  // Cast to TDetailModel
                .findFirst();

        return model.orElse(null); // Return the model if found, or null if not found
    }

    @Override
    public TDetailModel save(TDetailModel model) {
        // If the model already exists, remove it
        delete(model.id());
        modelsList.add((TListModel) model); // Add the new or updated model
        return model; // Return the saved model
    }
}
