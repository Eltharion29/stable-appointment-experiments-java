package healthtech.appointments;

/** Focused decision test; run with the command in the README. */
public final class AppointmentExperimentServiceTest {
    public static void main(String[] args) {
        AppointmentExperimentService service = new AppointmentExperimentService();
        AppointmentExperimentService.Assignment first = service.assign("patient-course-17", true);
        AppointmentExperimentService.Assignment second = service.assign("patient-course-17", true);
        if (!first.workflow().equals(second.workflow())) {
            throw new AssertionError("The same patient must keep the same workflow.");
        }
        AppointmentExperimentService.Assignment disabled = service.assign("patient-course-17", false);
        if (!disabled.workflow().equals("standard")) {
            throw new AssertionError("A disabled experiment must select the standard workflow.");
        }
        System.out.println("stable assignment verified: " + first.workflow());
    }
}
