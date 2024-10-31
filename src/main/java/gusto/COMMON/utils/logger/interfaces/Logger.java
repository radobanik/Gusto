package gusto.COMMON.utils.logger.interfaces;

import org.springframework.stereotype.Component;

public interface Logger {
    void logInfo(String message);

    void logWarning(String message);

    void logError(String message);

    void close();

    void init(String logsPath);
}
