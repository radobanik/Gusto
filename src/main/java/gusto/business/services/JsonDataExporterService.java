package gusto.business.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import gusto.business.services.interfaces.DataExporterService;
import gusto.common.utils.logger.interfaces.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Paths;

@Component
public class JsonDataExporterService implements DataExporterService {

    private final Logger logger;
    private final ObjectMapper mapper;

    @Autowired
    public JsonDataExporterService(Logger logger) {
        this.logger = logger;
        this.mapper = new ObjectMapper();
    }

    @Override
    public <T> void exportData(String filePath, Class<T> type, T data) throws Exception {
        logger.logInfo("Exporting data to " + filePath);

        String jsonData = mapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(data);
        Files.write(Paths.get(filePath), jsonData.getBytes());

        logger.logInfo("Data exported successfully to " + filePath);
    }
}
