package gusto.COMMON.utils.logger;

import gusto.COMMON.utils.logger.interfaces.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.SimpleFormatter;

@Component
public class FileLogger implements Logger {
    private final java.util.logging.Logger logger;
    private FileHandler fileHandler;

    public FileLogger() {
        logger = java.util.logging.Logger.getLogger(FileLogger.class.getName());
        logger.setLevel(Level.ALL);
    }

    public void init(String filePath) {
        try {
            new File(filePath).getParentFile().mkdirs();
            fileHandler = new FileHandler(filePath, true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
        } catch (IOException e) {
            e.printStackTrace();

            logger.addHandler(new ConsoleHandler());
        }
    }

    public void logInfo(String message) {
        logger.info(message);
    }

    public void logWarning(String message) {
        logger.warning(message);
    }

    public void logError(String message) {
        logger.severe(message);
    }

    public void close() {
        if (fileHandler != null) {
            fileHandler.close();
        }
    }
}
