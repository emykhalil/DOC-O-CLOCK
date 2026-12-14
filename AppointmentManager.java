/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

import finalproject.filehandling.FileHandler;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentManager {

    private List<Appointment> appointments;
    private FileHandler fileHandler;
    private PatientManager patientManager;
    private StaffManager staffManager;

    public AppointmentManager(FileHandler fileHandler,
                              PatientManager patientManager,
                              StaffManager staffManager) {

        this.fileHandler = fileHandler;
        this.patientManager = patientManager;
        this.staffManager = staffManager;
        this.appointments = new ArrayList<>();
    }

    public void loadFromFile() {
        appointments = fileHandler.loadAppointments();
    }

    // BOOK APPOINTMENT
    public synchronized String book(String patientId, String doctorId,
                                    LocalDate date, LocalTime time) {

        Patient patient = patientManager.findById(patientId);
        Doctor doctor = staffManager.findDoctor(doctorId);

        if (patient == null || !patient.isActive()) {
            return "Patient does not exist or is inactive.";
        }

        if (doctor == null || !doctor.isActive()) {
            return "Doctor does not exist or is inactive.";
        }

        if (date == null || time == null) {
            return "Date and time are required.";
        }

        if (date.isBefore(LocalDate.now())
                || (date.equals(LocalDate.now())
                && !time.isAfter(LocalTime.now()))) {
            return "Cannot book an appointment in the past.";
        }

        int slotMinutes = doctor.getSlotMinutes();

        if (slotMinutes <= 0) {
            return "Invalid doctor slot duration.";
        }

        LocalTime endTime = time.plusMinutes(slotMinutes);

        if (time.isBefore(doctor.getWorkStart())
                || endTime.isAfter(doctor.getWorkEnd())) {
            return "Time is outside doctor's working hours.";
        }

        if (!isSlotFree(doctorId, date, time, endTime, null)) {
            return "This time slot is already booked.";
        }

        String id = nextId();

        Appointment appointment = new Appointment(
                id,
                patientId,
                doctorId,
                doctor.getDepartmentId(),
                date,
                time,
                endTime,
                AppointmentStatus.BOOKED
        );

        appointments.add(appointment);

        if (!fileHandler.saveAppointments(appointments)) {
            appointments.remove(appointment);
            return "Could not save appointment.";
        }

        return "Appointment booked successfully. ID: " + id;
    }

    // RESCHEDULE APPOINTMENT
    public synchronized String reschedule(String id,
                                          LocalDate date,
                                          LocalTime time) {

        Appointment appointment = findById(id);

        if (appointment == null) {
            return "Appointment not found.";
        }

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            return "Only booked appointments can be rescheduled.";
        }

        Patient patient = patientManager.findById(
                appointment.getPatientId());

        Doctor doctor = staffManager.findDoctor(
                appointment.getDoctorId());

        if (patient == null || !patient.isActive()) {
            return "Patient does not exist or is inactive.";
        }

        if (doctor == null || !doctor.isActive()) {
            return "Doctor does not exist or is inactive.";
        }

        if (date == null || time == null) {
            return "Date and time are required.";
        }

        if (date.isBefore(LocalDate.now())
                || (date.equals(LocalDate.now())
                && !time.isAfter(LocalTime.now()))) {
            return "Cannot reschedule to a past date or time.";
        }

        int slotMinutes = doctor.getSlotMinutes();

        if (slotMinutes <= 0) {
            return "Invalid doctor slot duration.";
        }

        LocalTime endTime = time.plusMinutes(slotMinutes);

        if (time.isBefore(doctor.getWorkStart())
                || endTime.isAfter(doctor.getWorkEnd())) {
            return "Time is outside doctor's working hours.";
        }

        if (!isSlotFree(appointment.getDoctorId(), date,
                time, endTime, id)) {
            return "This time slot is already booked.";
        }

        LocalDate oldDate = appointment.getDate();
        LocalTime oldStart = appointment.getStartTime();
        LocalTime oldEnd = appointment.getEndTime();

        appointment.reschedule(date, time, endTime);

        if (!fileHandler.saveAppointments(appointments)) {
            appointment.reschedule(oldDate, oldStart, oldEnd);
            return "Could not save rescheduled appointment.";
        }

        return "Appointment rescheduled successfully.";
    }

    // CANCEL APPOINTMENT
    public synchronized String cancel(String id) {
        return changeAppointmentState(id, "cancel");
    }

    // CHECK IN
    public synchronized String checkIn(String id) {
        return changeAppointmentState(id, "checkIn");
    }

    // START APPOINTMENT
    public synchronized String start(String id) {
        return changeAppointmentState(id, "start");
    }

    // COMPLETE APPOINTMENT
    public synchronized String complete(String id) {
        return changeAppointmentState(id, "complete");
    }

    // MARK NO SHOW
    public synchronized String markNoShow(String id) {
        return changeAppointmentState(id, "markNoShow");
    }

    // HANDLE STATE CHANGES AND SAVE
    private String changeAppointmentState(String id, String action) {

        Appointment appointment = findById(id);

        if (appointment == null) {
            return "Appointment not found.";
        }

        AppointmentState oldState = appointment.getState();
        String result;

        switch (action) {
            case "cancel":
                result = appointment.cancel();
                break;

            case "checkIn":
                result = appointment.checkIn();
                break;

            case "start":
                result = appointment.start();
                break;

            case "complete":
                result = appointment.complete();
                break;

            case "markNoShow":
                result = appointment.markNoShow();
                break;

            default:
                return "Invalid appointment action.";
        }

        if (oldState != appointment.getState()) {

            if (!fileHandler.saveAppointments(appointments)) {
                appointment.setState(oldState);
                return "Could not save appointment changes.";
            }
        }

        return result;
    }

    // GET AVAILABLE SLOTS
    public List<LocalTime> getAvailableSlots(String doctorId,
                                              LocalDate date) {

        List<LocalTime> slots = new ArrayList<>();

        Doctor doctor = staffManager.findDoctor(doctorId);

        if (doctor == null || !doctor.isActive() || date == null) {
            return slots;
        }

        if (date.isBefore(LocalDate.now())) {
            return slots;
        }

        int slotMinutes = doctor.getSlotMinutes();

        if (slotMinutes <= 0) {
            return slots;
        }

        LocalTime time = doctor.getWorkStart();

        while (!time.plusMinutes(slotMinutes).isAfter(
                doctor.getWorkEnd())) {

            LocalTime endTime = time.plusMinutes(slotMinutes);

            boolean isFutureSlot = !date.equals(LocalDate.now())
                    || time.isAfter(LocalTime.now());

            if (isFutureSlot && isSlotFree(
                    doctorId, date, time, endTime, null)) {
                slots.add(time);
            }

            time = time.plusMinutes(slotMinutes);
        }

        return slots;
    }

    // GET DOCTOR SCHEDULE
    public List<Appointment> getDoctorSchedule(String doctorId,
                                                LocalDate date) {

        List<Appointment> result = new ArrayList<>();

        for (Appointment appointment : appointments) {

            if (appointment.getDoctorId().equals(doctorId)
                    && appointment.getDate().equals(date)) {
                result.add(appointment);
            }
        }

        return result;
    }

    // GET APPOINTMENTS BY DATE
    public List<Appointment> getByDate(LocalDate date) {

        List<Appointment> result = new ArrayList<>();

        for (Appointment appointment : appointments) {

            if (appointment.getDate().equals(date)) {
                result.add(appointment);
            }
        }

        return result;
    }

    // FIND APPOINTMENT BY ID
    public Appointment findById(String id) {

        for (Appointment appointment : appointments) {

            if (appointment.getAppointmentId().equals(id)) {
                return appointment;
            }
        }

        return null;
    }

    // CHECK SLOT AVAILABILITY
    private boolean isSlotFree(String doctorId,
                               LocalDate date,
                               LocalTime start,
                               LocalTime end,
                               String excludedId) {

        for (Appointment appointment : appointments) {

            if (!appointment.getDoctorId().equals(doctorId)
                    || !appointment.getDate().equals(date)
                    || appointment.getStatus()
                    == AppointmentStatus.CANCELLED
                    || appointment.getStatus()
                    == AppointmentStatus.NO_SHOW
                    || appointment.getAppointmentId().equals(excludedId)) {
                continue;
            }

            boolean overlaps =
                    start.isBefore(appointment.getEndTime())
                    && end.isAfter(appointment.getStartTime());

            if (overlaps) {
                return false;
            }
        }

        return true;
    }

    // GENERATE NEXT APPOINTMENT ID
    private String nextId() {

        int max = 0;

        for (Appointment appointment : appointments) {

            String id = appointment.getAppointmentId();

            try {
                int number = Integer.parseInt(
                        id.replaceAll("[^0-9]", ""));

                if (number > max) {
                    max = number;
                }

            } catch (NumberFormatException e) {
                // Ignore IDs without numbers.
            }
        }

        return String.format("APT%03d", max + 1);
    }
}