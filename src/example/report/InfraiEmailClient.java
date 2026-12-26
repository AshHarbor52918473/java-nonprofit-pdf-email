package example.report;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;

public final class InfraiEmailClient {
    private final String key;
    private final HttpClient http;

    public InfraiEmailClient(String key) {
        if (key == null || key.isBlank()) throw new IllegalArgumentException("INFRAI_API_KEY is required");
        this.key = key;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String send(Report report, byte[] pdf) throws IOException, InterruptedException {
        String body = "PDF report (base64):\n" + Base64.getEncoder().encodeToString(pdf);
        String json = "{\"to\":\"" + json(report.recipient()) + "\",\"subject\":\"" + json(report.subject()) + "\",\"body\":\"" + json(body) + "\"}";
        // Canonical request: POST https://api.infrai.cc/v1/email/send
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.infrai.cc/v1/email/send"))
                    .timeout(Duration.ofSeconds(30)).header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json").header("Idempotency-Key", report.kind() + "-" + report.recipient())
                    .method("POST", HttpRequest.BodyPublishers.ofString(json)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (!envelope.contains("\"ok\":false")) {
                if (response.statusCode() >= 200 && response.statusCode() < 300) return messageId(envelope);
                throw new IOException("email request returned HTTP " + response.statusCode());
            }
            if (response.statusCode() == 429 && attempt < 3) { Thread.sleep((1L << attempt) * 1000L); continue; }
            throw new IOException("email request rejected: " + error(envelope));
        }
        throw new IOException("email request did not complete");
    }

    private String messageId(String envelope) { int p = envelope.indexOf("\"message_id\":\""); if (p < 0) return "accepted"; int start = p + 15; int end = envelope.indexOf('"', start); return envelope.substring(start, end); }
    private String error(String envelope) { int p = envelope.indexOf("\"error\""); return p < 0 ? "unknown error" : envelope.substring(p); }
    private String json(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n"); }
}
