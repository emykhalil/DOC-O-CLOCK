/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */

public class CompletedState implements AppointmentState {

    @Override
    public String checkIn(Appointment a) {
        return "Appointment is already completed";
    }

    @Override
    public String start(Appointment a) {
        return "Appointment is already completed";
    }

    @Override
    public String complete(Appointment a) {
        return "Appointment is already completed";
    }

    @Override
    public String cancel(Appointment a) {
        return "Cannot cancel a completed appointment";
    }

    @Override
    public String markNoShow(Appointment a) {
        return "Appointment is already completed";
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.COMPLETED;
    }
}
