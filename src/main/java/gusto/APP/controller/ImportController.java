package gusto.APP.controller;

import gusto.APP.view.dialogs.ExportDialog;
import gusto.APP.view.dialogs.ImportDialog;
import gusto.AppContext;
import gusto.BL.loaders.RecipeLoader;
import gusto.BL.models.RecipeFilterModel;
import gusto.BL.models.RecipeImportOptionsModel;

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
        boolean overwrite = dialog.overwrite();
        if (Objects.isNull(file)) {
            showWarning("Select some file");
            return false;
        }

        if (!file.exists() || !file.canWrite()) {
            showWarning("File does not exists or can not be written to");
            return false;
        }

        var loader = AppContext.getClass(RecipeLoader.class);
        try {
            loader.importRecipes(file.getAbsolutePath(), new RecipeImportOptionsModel(overwrite));
        } catch (Exception e) {
            showWarning(e.getMessage());
            return false;
        }

        return true;
    }
}
