package healthtech.appointments;

import java.nio.charset.StandardCharsets;

/** Business layer for a patient-safe appointment workflow choice. */
public final class AppointmentExperimentService {
    public Assignment assign(String patientId, boolean experimentEnabled) {
        if (!experimentEnabled) {
            return new Assignment(patientId, "standard", "Use the established appointment reminder.");
        }
        int bucket = Math.floorMod(fnv1a(patientId), 100);
        String workflow = bucket < 50 ? "standard" : "guided";
        String notification = workflow.equals("guided")
            ? "Confirm appointment details before sending the reminder."
            : "Send the established appointment reminder.";
        return new Assignment(patientId, workflow, notification);
    }

    private static int fnv1a(String value) {
        int hash = 0x811c9dc5;
        for (byte b : value.getBytes(StandardCharsets.UTF_8)) {
            hash ^= b & 0xff;
            hash *= 0x01000193;
        }
        return hash;
    }

    public record Assignment(String patientId, String workflow, String notification) { }
}
