package gusto.business.services.interfaces;

public interface DataImporterService {
    <T> T importData(String filePath, Class<T> type) throws Exception;
}
