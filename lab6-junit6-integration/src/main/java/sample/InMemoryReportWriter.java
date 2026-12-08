package sample;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryReportWriter implements ReportWriter {
    private final Map<String, String> reports = new HashMap<>();

    @Override
    public void save(String key, String report) {
        reports.put(key, report);
    }

    public Optional<String> find(String key) {
        return Optional.ofNullable(reports.get(key));
    }

    public int size() {
        return reports.size();
    }
}
