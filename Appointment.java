/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */
import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {

    private String appointmentId;
    private String patientId;
    private String doctorId;
    private String departmentId;

    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    private AppointmentState state;

    public Appointment(String appointmentId,
                       String patientId,
                       String doctorId,
                       String departmentId,
                       LocalDate date,
                       LocalTime startTime,
                       LocalTime endTime) {

        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.departmentId = departmentId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;

        this.state = new BookedState();
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public AppointmentState getState() {
        return state;
    }

    public AppointmentStatus getStatus() {
        return state.getStatus();
    }

    public void setState(AppointmentState s) {
        this.state = s;
    }

    public String checkIn() {
        return state.checkIn(this);
    }

    public String start() {
        return state.start(this);
    }

    public String complete() {
        return state.complete(this);
    }

    public String cancel() {
        return state.cancel(this);
    }

    public String markNoShow() {
        return state.markNoShow(this);
    }

    public String reschedule(LocalDate date,
                             LocalTime start,
                             LocalTime end) {

        this.date = date;
        this.startTime = start;
        this.endTime = end;

        return "Appointment rescheduled successfully";
    }
}