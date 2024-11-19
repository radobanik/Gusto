package gusto.business.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import gusto.business.services.interfaces.DataImporterService;
import gusto.common.utils.logger.interfaces.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Paths;

@Component
public class JsonDataImporterService implements DataImporterService {

    private final Logger logger;
    private  final ObjectMapper mapper;

    @Autowired
    public JsonDataImporterService(Logger logger) {
        this.logger = logger;
        this.mapper = new ObjectMapper();
    }

    @Override
    public <T> T importData(String filePath, Class<T> type) throws Exception {
        // TODO: logger
        return mapper.readValue(Files.newBufferedReader(Paths.get(filePath)), type);
    }
}
