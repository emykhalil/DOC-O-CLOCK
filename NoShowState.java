/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */

public class NoShowState implements AppointmentState {

    @Override
    public String checkIn(Appointment a) {
        return "Patient was marked as no-show";
    }

    @Override
    public String start(Appointment a) {
        return "Patient did not attend";
    }

    @Override
    public String complete(Appointment a) {
        return "Patient did not attend";
    }

    @Override
    public String cancel(Appointment a) {
        return "Appointment is already marked as no-show";
    }

    @Override
    public String markNoShow(Appointment a) {
        return "Appointment is already marked as no-show";
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.NO_SHOW;
    }
}
