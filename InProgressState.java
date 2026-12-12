/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */

public class InProgressState implements AppointmentState {

    @Override
    public String checkIn(Appointment a) {
        return "Consultation is already in progress";
    }

    @Override
    public String start(Appointment a) {
        return "Consultation has already started";
    }

    @Override
    public String complete(Appointment a) {
        a.setState(new CompletedState());
        return "Consultation completed successfully";
    }

    @Override
    public String cancel(Appointment a) {
        return "Cannot cancel an appointment in progress";
    }

    @Override
    public String markNoShow(Appointment a) {
        return "Patient has already attended";
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.IN_PROGRESS;
    }
}
