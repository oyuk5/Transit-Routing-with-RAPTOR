package DB.FillTables;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;

public class CSVHeaderProcessor {
    public List<String> getHeaders(BufferedReader reader) throws Exception {
        String headerLine = reader.readLine();
        if (headerLine == null) {
            throw new Exception("CSV file is empty");
        }
        String[] headers = headerLine.split(",");
        List<String> cleanHeaders = new ArrayList<>();
        for (String header : headers) {
            cleanHeaders.add(cleanColumnName(header));
        }
        return cleanHeaders;
    }

    private String cleanColumnName(String input) {
        if (input == null) {
            return "";
        }
        if (input.startsWith("\uFEFF")) {
            input = input.substring(1);
        }
        return input
                .replace("?", "")
                .replace("\"", "")
                .replace("'", "")
                .trim();
    }
}
