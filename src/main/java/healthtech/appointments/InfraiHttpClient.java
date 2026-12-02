package healthtech.appointments;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small HTTP boundary that decodes an Infrai envelope before classifying status. */
public final class InfraiHttpClient {
    private static final Pattern OK = Pattern.compile("\\\"ok\\\"\\s*:\\s*(true|false)");
    private static final Pattern ERROR = Pattern.compile("\\\"error\\\"\\s*:\\s*\\{[^}]*\\\"code\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"");
    private final HttpClient client = HttpClient.newHttpClient();
    private final InfraiSettings settings;

    public InfraiHttpClient(InfraiSettings settings) {
        this.settings = settings;
    }

    public String request(String method, String path) {
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpResponse<String> response = send(method, path);
            String body = response.body();
            boolean ok = envelopeOk(body);
            if (response.statusCode() == 429 && attempt < 2) {
                pause(response.headers().firstValue("Retry-After").orElse(null), attempt);
                continue;
            }
            if (!ok) {
                if (response.statusCode() >= 500) {
                    throw new IllegalStateException("Infrai request could not be completed.");
                }
                throw new InfraiBusinessException(errorCode(body), response.statusCode());
            }
            if (response.statusCode() >= 500) {
                throw new IllegalStateException("Infrai request could not be completed.");
            }
            return body;
        }
        throw new IllegalStateException("Infrai request could not be completed.");
    }

    private HttpResponse<String> send(String method, String path) {
        HttpRequest request = HttpRequest.newBuilder(settings.baseUrl().resolve(path))
            .header("Authorization", "Bearer " + settings.apiKey())
            .header("Accept", "application/json")
            .timeout(Duration.ofSeconds(20))
            .method(method, HttpRequest.BodyPublishers.noBody())
            .build();
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Appointment service could not contact Infrai.", exception);
        }
    }

    private static boolean envelopeOk(String body) {
        Matcher match = OK.matcher(body);
        if (!match.find()) {
            throw new IllegalStateException("Infrai returned an unreadable envelope.");
        }
        return Boolean.parseBoolean(match.group(1));
    }

    private static String errorCode(String body) {
        Matcher match = ERROR.matcher(body);
        return match.find() ? match.group(1) : "Request rejected";
    }

    private static void pause(String retryAfter, int attempt) {
        long milliseconds = retryAfter == null ? 250L << attempt : Long.parseLong(retryAfter) * 1000L;
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Appointment service retry was interrupted.", exception);
        }
    }

    public static final class InfraiBusinessException extends RuntimeException {
        private final int status;

        public InfraiBusinessException(String code, int status) {
            super(code);
            this.status = status;
        }

        public int status() {
            return status;
        }
    }
}
