/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */

public class CheckedInState implements AppointmentState {

    @Override
    public String checkIn(Appointment a) {
        return "Patient is already checked in";
    }

    @Override
    public String start(Appointment a) {
        a.setState(new InProgressState());
        return "Consultation started successfully";
    }

    @Override
    public String complete(Appointment a) {
        return "Consultation has not started yet";
    }

    @Override
    public String cancel(Appointment a) {
        a.setState(new CancelledState());
        return "Appointment cancelled successfully";
    }

    @Override
    public String markNoShow(Appointment a) {
        return "Patient has already checked in";
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CHECKED_IN;
    }
}
