package example.property;

import java.util.List;

public final class PropertyExportServiceTest {
    public static void main(String[] args) {
        PropertyExport export = new PropertyExportService().build(
                "building-17", List.of("leak-204"), List.of("lease-17.pdf"), List.of("fire-door-2026-11-02"));
        String expected = "property_id,kind,value\n"
                + "building-17,maintenance_request,leak-204\n"
                + "building-17,tenant_document,lease-17.pdf\n"
                + "building-17,inspection_reminder,fire-door-2026-11-02\n";
        if (!expected.equals(export.csv())) throw new AssertionError(export.csv());
        System.out.println("export decision verified");
    }
}
