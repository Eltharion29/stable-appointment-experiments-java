package healthtech.appointments;

/** Regression checks for decoding the boolean FlagValue inside its API envelope. */
public final class PatientProfileGatewayTest {
    public static void main(String[] args) {
        for (String spacing : new String[]{"", " ", "\n\t", "\r\n "}) {
            check("{\"ok\":true,\"data\":{\"value\" :" + spacing + "true}}", true);
            check("{\"ok\":true,\"data\":{\"value\" :" + spacing + "false}}", false);
        }
        check("{\"ok\":true,\"data\":{\"value\":false,\"metadata\":{\"value\":true}}}", false);
        check("{\"ok\":true,\"data\":{\"v\\u0061lue\":true}}", true);
        for (String invalid : new String[]{"{}", "{\"data\":{\"value\":\"true\"}}", "{\"data\":{\"value\":true}}garbage"}) {
            try {
                PatientProfileGateway.decodeExperimentEnabled(invalid);
                throw new AssertionError("Invalid FlagValue was accepted");
            } catch (IllegalStateException expected) { }
        }
        System.out.println("FlagValue JSON decoding verified");
    }

    private static void check(String envelope, boolean expected) {
        if (PatientProfileGateway.decodeExperimentEnabled(envelope) != expected) {
            throw new AssertionError("Incorrect flag value for " + envelope);
        }
    }
}
