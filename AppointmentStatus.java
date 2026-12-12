/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */
public enum AppointmentStatus {

    BOOKED,
    CHECKED_IN,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    NO_SHOW;

    public AppointmentState toState() {

        switch (this) {

            case BOOKED:
                return new BookedState();

            case CHECKED_IN:
                return new CheckedInState();

            case IN_PROGRESS:
                return new InProgressState();

            case COMPLETED:
                return new CompletedState();

            case CANCELLED:
                return new CancelledState();

            case NO_SHOW:
                return new NoShowState();

            default:
                return new BookedState();
        }
    }
}