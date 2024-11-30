package gusto.persistence.database;

import gusto.app.config.ConfigLoader;
import gusto.app.config.DatabaseConfig;
import gusto.app.model.ImportMode;
import gusto.business.loaders.RecipeLoader;
import gusto.business.models.RecipeImportOptionsModel;
import gusto.persistence.database.exceptions.BackupException;
import gusto.persistence.database.interfaces.DbBackupManager;
import gusto.persistence.database.interfaces.DbContext;
import org.h2.tools.Backup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.*;
import java.sql.SQLException;

@Component
public class H2DbBackupManager implements DbBackupManager {
    private final String backupPath = "data/backup.json";
    private final RecipeLoader loader;
    private final DbContext dbContext;

    @Autowired
    public H2DbBackupManager(RecipeLoader loader, DbContext dbContext) {
        this.loader = loader;
        this.dbContext = dbContext;
    }

    @Override
    public void backup() throws BackupException {
        try {
            loader.exportRecipes(backupPath , null);
        } catch (Exception e) {
            throw new BackupException("Failed to create backup", e);
        }
    }

    @Override
    public void restore() throws BackupException {
        try {
            dbContext.dropAllTables();
            dbContext.initializeDatabase();
            loader.importRecipes(backupPath, ImportMode.OVERWRITE, true);
        } catch (Exception e) {
            throw new BackupException("Failed to restore database", e);
        }

        File file = new File(backupPath);
        file.delete();
    }
}
