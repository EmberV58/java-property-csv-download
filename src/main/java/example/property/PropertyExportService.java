package example.property;

import java.util.ArrayList;
import java.util.List;

public final class PropertyExportService {
    public PropertyExport build(String propertyId, List<String> maintenanceRequests,
                                List<String> tenantDocuments, List<String> inspectionReminders) {
        List<String> rows = new ArrayList<>();
        maintenanceRequests.forEach(value -> rows.add(propertyId + ",maintenance_request," + value));
        tenantDocuments.forEach(value -> rows.add(propertyId + ",tenant_document," + value));
        inspectionReminders.forEach(value -> rows.add(propertyId + ",inspection_reminder," + value));
        return new PropertyExport(propertyId, rows);
    }
}
