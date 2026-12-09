package example.property;

import java.util.List;

public record PropertyExport(String propertyId, List<String> rows) {
    public String csv() {
        return "property_id,kind,value\n" + String.join("\n", rows) + "\n";
    }
}
