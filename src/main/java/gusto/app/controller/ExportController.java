package gusto.app.controller;

import gusto.AppContext;
import gusto.app.model.ExportModel;
import gusto.app.view.dialogs.ExportDialog;
import gusto.business.loaders.RecipeLoader;
import gusto.business.models.RecipeFilterModel;

import java.io.File;
import java.util.Objects;

public class ExportController extends ModelDialogController<ExportModel, ExportDialog> {
    private final RecipeFilterModel filterModel;

    public ExportController(RecipeFilterModel filterModel) {
        super(new ExportDialog());
        this.filterModel = filterModel;
    }

    @Override
    protected ExportModel getEntity() {
        String path = dialog.getFile().getAbsolutePath();
        boolean exportFilteredOnly = dialog.getExportFilteredOnly();
        if (!path.endsWith(".json")) {
            path = path + ".json";
        }
        return new ExportModel(path, exportFilteredOnly ? filterModel : null);
    }

    @Override
    public boolean validateAndSave() {
        File file = dialog.getFile();

        if (Objects.isNull(file)) {
            showWarning("Select some file");
            return false;
        }

        return true;
    }
}
