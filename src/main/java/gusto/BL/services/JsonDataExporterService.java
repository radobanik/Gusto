package gusto.BL.services;

import gusto.BL.services.interfaces.DataExporterService;
import gusto.COMMON.utils.logger.interfaces.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class JsonDataExporterService implements DataExporterService {

    private final Logger logger;

    @Autowired
    public JsonDataExporterService(Logger logger) {
        this.logger = logger;
    }

    @Override
    public <T> void exportData(String filePath, Class<T> type, T data) throws Exception {

    }
}
