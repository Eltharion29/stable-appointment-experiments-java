package healthtech.appointments;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Resolves the person first, then reads the appointment experiment with the same stable key. */
public final class PatientProfileGateway {
    private final InfraiHttpClient infrai;
    private final String flagKey;

    public PatientProfileGateway(InfraiHttpClient infrai, String flagKey) {
        this.infrai = infrai;
        this.flagKey = flagKey;
    }

    public void confirmPatient(String patientId) {
        infrai.request("GET", "/v1/auth/user/get/" + pathSegment(patientId));
    }

    private static String pathSegment(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    public boolean appointmentExperimentEnabled() {
        String envelope = infrai.request("GET", "/v1/flags/get_value/" + pathSegment(flagKey));
        return decodeExperimentEnabled(envelope);
    }

    static boolean decodeExperimentEnabled(String envelope) {
        if (!(Json.decode(envelope) instanceof Map<?, ?> root)
                || !(root.get("data") instanceof Map<?, ?> data)
                || !(data.get("value") instanceof Boolean enabled)) {
            throw new IllegalStateException("Infrai returned an unreadable boolean FlagValue.");
        }
        return enabled;
    }
}
