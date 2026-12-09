package example.property;

import java.net.http.HttpClient;
import java.util.List;
import java.util.UUID;

public final class PropertyExportApplication {
    public static void main(String[] args) {
        PropertyExport export = new PropertyExportService().build(
                "building-17", List.of("leak-204"), List.of("lease-17.pdf"), List.of("fire-door-2026-11-02"));
        System.out.print(export.csv());
        if (System.getenv("INFRAI_API_KEY") != null) {
            try {
                InfraiClient client = new InfraiClient(HttpClient.newHttpClient(), System.getenv("INFRAI_API_KEY"));
                String bucket = System.getenv().getOrDefault("PROPERTY_EXPORT_BUCKET",
                        "property-exports-" + UUID.randomUUID().toString().substring(0, 8));
                String objectKey = "building-17.csv";
                client.createBucket(bucket);
                client.uploadCsv(bucket, objectKey, export.csv());
                client.generatePdf("# Property export\n\n" + export.csv());
                System.out.println("Download link: " + client.presignDownload(bucket, objectKey));
            } catch (Exception error) {
                throw new RuntimeException("Property export failed", error);
            }
        }
    }
}
