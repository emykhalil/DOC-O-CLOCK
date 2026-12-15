package finalproject.backend;

import java.time.LocalDate;

public class Consultation {

    private String id;
    private String appointmentId;
    private String patientId;
    private String doctorId;
    private LocalDate date;
    private String symptoms;
    private String diagnosis;
    private String notes;
    private VitalSigns vitals;
    private String tests;
    private boolean completed;

    // attributes for validation and GUI
    private boolean valid;
    private String validationMessage;

    public Consultation(String id, String appointmentId,
                        String patientId, String doctorId,
                        LocalDate date, String symptoms,
                        String diagnosis, String notes,
                        String bloodPressure, int heartRate,
                        double temperature, int oxygen,
                        String tests, boolean completed) {

        this.id = id;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.symptoms = symptoms;
        this.diagnosis = diagnosis;
        this.notes = notes;

        this.vitals = new VitalSigns(
                bloodPressure, heartRate, temperature, oxygen);

        this.tests = tests;
        this.completed = completed;

        validate();
    }

    // validate el consultation information
    private void validate() {
        // same taree2a zy el vital sign validation
        StringBuilder errors = new StringBuilder();

        if (id == null || id.trim().isEmpty()) {
            errors.append("Consultation ID is required. ");
        }

        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            errors.append("Appointment ID is required. ");
        }

        if (patientId == null || patientId.trim().isEmpty()) {
            errors.append("Patient ID is required. ");
        }

        if (doctorId == null || doctorId.trim().isEmpty()) {
            errors.append("Doctor ID is required. ");
        }

        if (date == null) {
            errors.append("Consultation date is required. ");
        }

        if (vitals == null) {
            errors.append("Vital signs are required. ");
        } else if (!vitals.isValid()) {
            errors.append("Invalid vital signs: ")
                  .append(vitals.getValidationMessage())
                  .append(" ");
        }

        validationMessage = errors.toString().trim();
        valid = validationMessage.isEmpty();
    }

    //check whether the consultation is valid
    public boolean isValid() {
        validate();
        return valid;
    }

    // Return validation errors for the GUI
    public String getValidationMessage() {
        validate();
        return validationMessage;
    }

    //getters and setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
        validate();
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
        validate();
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
        validate();
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
        validate();
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
        validate();
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public VitalSigns getVitals() {
        return vitals;
    }

    public void setVitals(VitalSigns vitals) {
        if (vitals != null) {
            this.vitals = vitals;
        }
        validate();
    }

    public String getBloodPressure() {
        return vitals.getBloodPressure();
    }

    public int getHeartRate() {
        return vitals.getHeartRate();
    }

    public double getTemperature() {
        return vitals.getTemperature();
    }

    public int getOxygen() {
        return vitals.getOxygen();
    }

    public String getTests() {
        return tests;
    }

    public void setTests(String tests) {
        this.tests = tests;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    //add a requested test
    public void addTest(String testName) {

        if (testName == null || testName.trim().isEmpty()) {
            return;
        }

        if (tests == null || tests.trim().isEmpty()) {
            tests = testName.trim();
        } 
        // seperate mben kol test b comma 
        else {
            tests += ", " + testName.trim();
        }
    }
}
