package gusto.common.utils.logger.interfaces;

public interface Logger {
    void logInfo(String message);

    void logWarning(String message);

    void logError(String message);

    void close();

    void init(String logsPath);
}
