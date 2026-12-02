package healthtech.appointments;

/** Spring-style controller boundary, kept dependency-free for a copyable example. */
public final class AppointmentWorkflowController {
    private final PatientProfileGateway patients;
    private final AppointmentExperimentService experiments;

    public AppointmentWorkflowController(PatientProfileGateway patients, AppointmentExperimentService experiments) {
        this.patients = patients;
        this.experiments = experiments;
    }

    public ClientResponse chooseWorkflow(String patientId) {
        try {
            patients.confirmPatient(patientId);
            return ClientResponse.ok(experiments.assign(patientId, patients.appointmentExperimentEnabled()));
        } catch (InfraiHttpClient.InfraiBusinessException rejected) {
            return ClientResponse.rejected(rejected.status(), "Patient request was not accepted.");
        }
    }

    public record ClientResponse(int status, AppointmentExperimentService.Assignment assignment, String message) {
        static ClientResponse ok(AppointmentExperimentService.Assignment assignment) {
            return new ClientResponse(200, assignment, "Appointment workflow selected.");
        }

        static ClientResponse rejected(int status, String message) {
            return new ClientResponse(status, null, message);
        }
    }
}
