package gusto.app.controller;

import gusto.AppContext;
import gusto.app.view.dialogs.ExportDialog;
import gusto.business.loaders.RecipeLoader;
import gusto.business.models.RecipeFilterModel;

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
        boolean exportFilteredOnly = dialog.getExportFilteredOnly();
        if (Objects.isNull(file)) {
            showWarning("Select some file");
            return false;
        }

        var loader = AppContext.getClass(RecipeLoader.class);
        try {
            String path = file.getAbsolutePath();
            if (!path.endsWith(".json")) {
                path = path + ".json";
            }
            loader.exportRecipes(path, exportFilteredOnly ? filterModel : null);
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
            return false;
        }

        return true;
    }
}
