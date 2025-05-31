package DB.FillTables;

import java.util.ArrayList;
import java.util.List;

public class ColumnMapper {
    public ArrayList<Integer> mapColumns(List<String> csvHeaders, List<String> tableColumns) {
        ArrayList<Integer> columnMapping = new ArrayList<>();
        for (String tableColumn : tableColumns) {
            for (int i = 0; i < csvHeaders.size(); i++) {
                if (tableColumn.equalsIgnoreCase(csvHeaders.get(i))) {
                    columnMapping.add(i);
                    break;
                }
            }
        }
        return columnMapping;
    }
}
