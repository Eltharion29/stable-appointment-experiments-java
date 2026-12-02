package healthtech.appointments;

import java.net.URI;

/** Configuration layer: one credential and one base URL serve both API groups. */
public record InfraiSettings(URI baseUrl, String apiKey) {
    public static InfraiSettings fromEnvironment() {
        String apiKey = System.getenv("INFRAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Set INFRAI_API_KEY before running the appointment example.");
        }
        return new InfraiSettings(URI.create("https://api.infrai.cc"), apiKey);
    }
}
