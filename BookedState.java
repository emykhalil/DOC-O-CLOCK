/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */

public class BookedState implements AppointmentState {

    @Override
    public String checkIn(Appointment a) {
        a.setState(new CheckedInState());
        return "Patient checked in successfully";
    }

    @Override
    public String start(Appointment a) {
        return "Patient must check in first";
    }

    @Override
    public String complete(Appointment a) {
        return "Appointment has not started yet";
    }

    @Override
    public String cancel(Appointment a) {
        a.setState(new CancelledState());
        return "Appointment cancelled successfully";
    }

    @Override
    public String markNoShow(Appointment a) {
        a.setState(new NoShowState());
        return "Patient marked as no-show";
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.BOOKED;
    }
}
