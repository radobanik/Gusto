package gusto.APP.controller;

import gusto.APP.view.dialogs.EntityDialog;
import gusto.APP.view.dialogs.IngredientDialog;
import gusto.BL.models.IngredientModel;

public abstract class DatabaseModelDialogController<E, D extends EntityDialog> extends ModelDialogController<E, D> {
    public DatabaseModelDialogController(D dialog) {
        super(dialog);
    }

    /**
     * Sets model the dialog is showing.
     * By default, empty model(null) is being set and
     * new entity is being created when clicked OK. If
     * invalid model is being set, default one is being used.
     *
     * @param id id of model the dialog shows
     * @return false if there is no entity with such id
     */
    public abstract boolean setModel(int id);
}
