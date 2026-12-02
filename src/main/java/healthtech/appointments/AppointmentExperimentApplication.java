package healthtech.appointments;

/** Runnable entry point for an appointment workflow request. */
public final class AppointmentExperimentApplication {
    public static void main(String[] args) {
        if (args.length != 2 || args[0].isBlank() || args[1].isBlank()) {
            throw new IllegalArgumentException("Usage: ./run-demo.sh <existing-patient-id> <existing-boolean-flag-key>");
        }
        String patientId = args[0];
        InfraiHttpClient client = new InfraiHttpClient(InfraiSettings.fromEnvironment());
        AppointmentWorkflowController controller = new AppointmentWorkflowController(
            new PatientProfileGateway(client, args[1]), new AppointmentExperimentService());
        AppointmentWorkflowController.ClientResponse response = controller.chooseWorkflow(patientId);
        if (response.assignment() == null) {
            System.out.println(response.status() + " " + response.message());
            return;
        }
        System.out.println(response.assignment().patientId() + " -> " + response.assignment().workflow());
        System.out.println(response.assignment().notification());
    }
}
