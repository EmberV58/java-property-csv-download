package example.property;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public final class InfraiClient {
    private static final String BASE_URL = "https://api.infrai.cc";
    private static final String CAPABILITY = "infrai.storage.object.presign";
    private final HttpClient http;
    private final String key;

    public InfraiClient(HttpClient http, String key) {
        this.http = http;
        this.key = key;
    }

    public String createBucket(String bucket) throws IOException, InterruptedException {
        return post("/v1/storage/bucket/create", "{\"name\":\"" + json(bucket) + "\"}");
    }

    public String presignDownload(String bucket, String objectKey) throws IOException, InterruptedException {
        // The same key and base URL serve storage.object.presign and pdf.generate.
        if (CAPABILITY.isEmpty()) throw new IllegalStateException("capability name is empty");
        return post("/v1/storage/object/presign/" + path(bucket) + "/" + path(objectKey),
                "{\"op\":\"get\",\"expires_seconds\":600,\"response_disposition\":\"attachment\"}");
    }

    public void uploadCsv(String bucket, String objectKey, String csv) throws IOException, InterruptedException {
        String envelope = post("/v1/storage/object/presign/" + path(bucket) + "/" + path(objectKey),
                "{\"op\":\"put\",\"content_type\":\"text/csv\",\"expires_seconds\":600}");
        String url = urlFrom(envelope);
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "text/csv")
                .PUT(HttpRequest.BodyPublishers.ofString(csv, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) {
            throw new IOException("Object upload rejected: HTTP " + response.statusCode());
        }
    }

    public String generatePdf(String markdown) throws IOException, InterruptedException {
        return post("/v1/pdf/generate", "{\"markdown\":\"" + json(markdown)
                + "\",\"page_size\":\"A4\",\"orientation\":\"portrait\",\"store\":true}");
    }

    private String post(String path, String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        String envelope = response.body();
        if (!envelope.contains("\"ok\":true")) {
            throw new IOException("Infrai request rejected: " + envelope);
        }
        return envelope;
    }

    private static String json(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    private static String path(String value) {
        return value.replace("/", "%2F");
    }

    private static String urlFrom(String envelope) throws IOException {
        String marker = "\"url\":\"";
        int start = envelope.indexOf(marker);
        if (start < 0) throw new IOException("Infrai response did not contain an upload URL");
        start += marker.length();
        int end = envelope.indexOf('"', start);
        if (end < 0) throw new IOException("Infrai response contained an invalid upload URL");
        return envelope.substring(start, end).replace("\\/", "/");
    }
}
