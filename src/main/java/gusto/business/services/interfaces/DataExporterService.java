package gusto.business.services.interfaces;

public interface DataExporterService {
    <T> void exportData(String filePath, Class<T> type, T data) throws Exception;
}
