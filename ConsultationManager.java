
package finalproject.backend;

import finalproject.filehandling.FileHandler;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsultationManager {

    private List<Consultation> consultations;
    private FileHandler fileHandler;
    private AppointmentManager appointmentManager;

    // constructor 
    public ConsultationManager(FileHandler fileHandler,
                               AppointmentManager appointmentManager) {

        this.fileHandler = fileHandler;
        this.appointmentManager = appointmentManager;
        this.consultations = new ArrayList<>();
    }

    //load consultations from CSV
    public void loadFromFile() {
        consultations = fileHandler.loadConsultations();

        if (consultations == null) {
            consultations = new ArrayList<>();
        }
    }

    //start a consultation using an appointment ID
    public String start(String appointmentId) {

        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            return "Appointment ID is required.";
        }

        Appointment appointment =
                appointmentManager.findById(appointmentId);

        if (appointment == null) {
            return "Appointment not found.";
        }

        if (findByAppointment(appointmentId) != null) {
            return "A consultation already exists for this appointment.";
        }

        AppointmentState oldState = appointment.getState();

        String result = appointmentManager.start(appointmentId);
        //lao el appt state lesa zy m heya dont start a consult
        if (appointment.getState() == oldState) {
            return result;
        }

        //create an initial (basically empty)consultation record
        //then the doctor can enter the details later 
        //in save details el montzra
        Consultation consultation = new Consultation(
                nextId(),
                appointmentId,
                appointment.getPatientId(),
                appointment.getDoctorId(),
                appointment.getDate(),
                "",
                "",
                "",
                "",
                0,
                0.0,
                0,
                "",
                false
        );

        consultations.add(consultation);

        if (!fileHandler.saveConsultations(consultations)) {
            consultations.remove(consultation);
            return "Could not save consultation.";
        }

        return "Consultation started successfully. ID: "
                + consultation.getId();
    }

    //save consultation details
    public String saveDetails(String id,
                              String symptoms,
                              String diagnosis,
                              String notes,
                              VitalSigns vitals) {

        Consultation consultation = findById(id);

        if (consultation == null) {
            return "Consultation not found.";
        }

        if (symptoms == null || symptoms.trim().isEmpty()) {
            return "Symptoms are required.";
        }

        if (vitals == null) {
            return "Vital signs are required.";
        }

        //keep the old information in case saving fails
        String oldSymptoms = consultation.getSymptoms();
        String oldDiagnosis = consultation.getDiagnosis();
        String oldNotes = consultation.getNotes();
        VitalSigns oldVitals = consultation.getVitals();

        consultation.setSymptoms(symptoms.trim());
        consultation.setDiagnosis(diagnosis == null ? "" : diagnosis.trim());
        consultation.setNotes(notes == null ? "" : notes.trim());
        consultation.setVitals(vitals);

        if (!consultation.isValid()) {

            String message = consultation.getValidationMessage();

            consultation.setSymptoms(oldSymptoms);
            consultation.setDiagnosis(oldDiagnosis);
            consultation.setNotes(oldNotes);
            consultation.setVitals(oldVitals);

            return message;
        }

        if (!fileHandler.saveConsultations(consultations)) {

            consultation.setSymptoms(oldSymptoms);
            consultation.setDiagnosis(oldDiagnosis);
            consultation.setNotes(oldNotes);
            consultation.setVitals(oldVitals);

            return "Could not save consultation details.";
        }

        return "Consultation details saved successfully.";
    }

    //request a test for a consultation
    public String requestTest(String id, String testName) {

        Consultation consultation = findById(id);

        if (consultation == null) {
            return "Consultation not found.";
        }

        if (testName == null || testName.trim().isEmpty()) {
            return "Test name is required.";
        }

        String oldTests = consultation.getTests();

        consultation.addTest(testName);

        if (!fileHandler.saveConsultations(consultations)) {
            consultation.setTests(oldTests);
            return "Could not save test request.";
        }

        return "Test requested successfully.";
    }

    // Complete a consultation
    public String complete(String id) {

        Consultation consultation = findById(id);

        if (consultation == null) {
            return "Consultation not found.";
        }

        if (consultation.isCompleted()) {
            return "Consultation is already completed.";
        }

        if (consultation.getSymptoms() == null
                || consultation.getSymptoms().trim().isEmpty()) {
            return "Symptoms are required before completing the consultation.";
        }

        if (consultation.getDiagnosis() == null
                || consultation.getDiagnosis().trim().isEmpty()) {
            return "Diagnosis is required before completing the consultation.";
        }

        if (!consultation.isValid()) {
            return consultation.getValidationMessage();
        }

        Appointment appointment =
                appointmentManager.findById(consultation.getAppointmentId());

        if (appointment == null) {
            return "Related appointment not found.";
        }

        AppointmentState oldState = appointment.getState();

        consultation.setCompleted(true);

        if (!fileHandler.saveConsultations(consultations)) {
            consultation.setCompleted(false);
            return "Could not save completed consultation.";
        }

        String result =
                appointmentManager.complete(consultation.getAppointmentId());

        if (appointment.getState() == oldState) {

            consultation.setCompleted(false);
            fileHandler.saveConsultations(consultations);

            return result;
        }

        return "Consultation completed successfully.";
    }

    // Get all consultations belonging to a patient
    public List<Consultation> getByPatient(String patientId) {

        List<Consultation> result = new ArrayList<>();

        if (patientId == null) {
            return result;
        }

        for (Consultation consultation : consultations) {

            if (patientId.equals(consultation.getPatientId())) {
                result.add(consultation);
            }
        }

        return result;
    }

    // Find a consultation using its ID
    public Consultation findById(String id) {

        if (id == null) {
            return null;
        }

        for (Consultation consultation : consultations) {

            if (id.equals(consultation.getId())) {
                return consultation;
            }
        }

        return null;
    }

    // Find a consultation using its appointment ID
    public Consultation findByAppointment(String appointmentId) {

        if (appointmentId == null) {
            return null;
        }

        for (Consultation consultation : consultations) {

            if (appointmentId.equals(consultation.getAppointmentId())) {
                return consultation;
            }
        }

        return null;
    }

    //generates new unique ID's for new consultations
    private String nextId() {

        int max = 0;

        for (Consultation consultation : consultations) {

            String id = consultation.getId();

            if (id != null) {

                int number = 0;

                for (int i = 0; i < id.length(); i++) {

                    char character = id.charAt(i);

                    if (character >= '0' && character <= '9') {
                        number = number * 10 + (character - '0');
                    }
                }

                if (number > max) {
                    max = number;
                }
            }
        }

        return String.format("CON%03d", max + 1); //CON001,CON002 etc
    }
}
