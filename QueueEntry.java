/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

import java.time.LocalDateTime;

public class QueueEntry {

    private String token;
    private String appointmentId;
    private String doctorId;
    private LocalDateTime checkInTime;
    private Priority priority;
    private QueueStatus status;

    
    public QueueEntry(String token,
                      String appointmentId,
                      String doctorId,
                      LocalDateTime checkInTime,
                      Priority priority,
                      QueueStatus status) {

        this.token = token;
        this.appointmentId = appointmentId;
        this.doctorId = doctorId;
        this.checkInTime = checkInTime;
        this.priority = priority;
        this.status = status;
    }

    public String getToken() {
        return token;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public Priority getPriority() {
        return priority;
    }

    public QueueStatus getStatus() {
        return status;
    }

    public void setStatus(QueueStatus status) {
        this.status = status;
    }
}