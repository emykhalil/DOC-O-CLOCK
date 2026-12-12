/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */
import java.time.LocalTime;

public class Doctor extends Staff {

    private String departmentId;
    private String specialty;
    private double consultationFee;
    private int slotMinutes;
    private LocalTime workStart;
    private LocalTime workEnd;

    public Doctor(String id, String fullName,
                  String username, String password,
                  boolean active) {

        super(id, fullName, username, password, active);
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    public int getSlotMinutes() {
        return slotMinutes;
    }

    public void setSlotMinutes(int slotMinutes) {
        this.slotMinutes = slotMinutes;
    }

    public LocalTime getWorkStart() {
        return workStart;
    }

    public void setWorkStart(LocalTime workStart) {
        this.workStart = workStart;
    }

    public LocalTime getWorkEnd() {
        return workEnd;
    }

    public void setWorkEnd(LocalTime workEnd) {
        this.workEnd = workEnd;
    }

    public boolean isWorkingAt(LocalTime time) {
        return !time.isBefore(workStart)
                && time.isBefore(workEnd);
    }

    @Override
    public Role getRole() {
        return Role.DOCTOR;
    }
}