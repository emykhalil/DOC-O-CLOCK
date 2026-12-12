/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */

public class CancelledState implements AppointmentState {

    @Override
    public String checkIn(Appointment a) {
        return "Appointment is cancelled";
    }

    @Override
    public String start(Appointment a) {
        return "Appointment is cancelled";
    }

    @Override
    public String complete(Appointment a) {
        return "Appointment is cancelled";
    }

    @Override
    public String cancel(Appointment a) {
        return "Appointment is already cancelled";
    }

    @Override
    public String markNoShow(Appointment a) {
        return "Appointment is cancelled";
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CANCELLED;
    }
}
