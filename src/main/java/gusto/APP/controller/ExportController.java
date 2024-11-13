package gusto.APP.controller;

import gusto.APP.view.dialogs.EntityDialog;
import gusto.APP.view.dialogs.ExportDialog;
import gusto.AppContext;
import gusto.BL.loaders.RecipeLoader;
import gusto.BL.models.RecipeFilterModel;

import java.io.File;
import java.util.Objects;

public class ExportController extends ModelDialogController<Boolean, ExportDialog> {
    private final RecipeFilterModel filterModel;

    public ExportController(RecipeFilterModel filterModel) {
        super(new ExportDialog());
        this.filterModel = filterModel;
    }

    @Override
    protected Boolean getEntity() {
        return true;
    }

    @Override
    public boolean validateAndSave() {
        File file = dialog.getFile();
        boolean exportAssociatedOnly = dialog.getExportAssociatedOnly();
        if (Objects.isNull(file)) {
            showWarning("Specify file name");
            return false;
        }

        var loader = AppContext.getClass(RecipeLoader.class);
        try {
            loader.exportRecipes(file.getAbsolutePath(), exportAssociatedOnly ? filterModel : null);
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
            return false;
        }

        return true;
    }
}
