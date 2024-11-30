package gusto.persistence.database.interfaces;

import gusto.persistence.database.exceptions.BackupException;

import java.sql.SQLException;

public interface DbBackupManager {
    /**
     * Creates a backup of the database.
     *
     * @throws BackupException if an error occurs during backup.
     */
    void backup() throws BackupException;

    /**
     * Restores the database from a backup.
     *
     * @throws BackupException if an error occurs during restore.
     */
    void restore() throws BackupException;
}