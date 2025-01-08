package gusto.app.controller;

import gusto.AppContext;
import gusto.app.model.ImportMode;
import gusto.app.model.ImportModel;
import gusto.app.view.dialogs.ImportDialog;
import gusto.business.loaders.RecipeLoader;
import gusto.business.models.RecipeDataModel;

import java.io.File;
import java.util.Objects;

public class ImportController extends ModelDialogController<ImportModel, ImportDialog> {
    public ImportController() {
        super(new ImportDialog());
    }

    @Override
    protected ImportModel getEntity() {
        return new ImportModel(dialog.getFile().getAbsolutePath(), dialog.getImportMode());
    }

    @Override
    public boolean validateAndSave() {
        File file = dialog.getFile();
        if (Objects.isNull(file)) {
            showWarning("Select some file");
            return false;
        }

        if (!file.exists() || !file.canRead()) {
            showWarning("File does not exist or could not be read");
            return false;
        }

        return true;
    }
}
