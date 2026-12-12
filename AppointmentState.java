/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */
public interface AppointmentState {

    String checkIn(Appointment a);

    String start(Appointment a);

    String complete(Appointment a);

    String cancel(Appointment a);

    String markNoShow(Appointment a);

    AppointmentStatus getStatus();
}