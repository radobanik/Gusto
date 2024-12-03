package gusto.app.controller;

import gusto.AppContext;
import gusto.app.model.ImportMode;
import gusto.app.view.dialogs.ImportDialog;
import gusto.business.loaders.RecipeLoader;
import gusto.business.models.RecipeDataModel;
import gusto.business.models.RecipeImportOptionsModel;

import java.io.File;
import java.util.Objects;

public class ImportController extends ModelDialogController<Boolean, ImportDialog> {
    public ImportController() {
        super(new ImportDialog());
    }

    @Override
    protected Boolean getEntity() {
        return true;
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

        var loader = AppContext.getClass(RecipeLoader.class);
        try {
            RecipeDataModel res = loader.importRecipes(file.getAbsolutePath(), dialog.getImportMode(), false);
            if (dialog.getImportMode() == ImportMode.ABORT && res == null) {
                showWarning("Import aborted, conflicting entities");
            }
        } catch (Exception e) {
            showWarning(e.getMessage());
            return false;
        }

        return true;
    }
}
