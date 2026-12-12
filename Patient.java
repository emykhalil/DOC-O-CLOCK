/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */
import java.time.LocalDate;
import java.time.Period;

public class Patient extends Person {

    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private String emergencyContact;
    private String status;

    public Patient(String id, String fullName,
                   String phone, String address,
                   LocalDate dateOfBirth,
                   String emergencyContact, String status) {

        super(id, fullName);

        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.emergencyContact = emergencyContact;
        this.status = status;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setEmergencyContact(String value) {
        this.emergencyContact = value;
    }

    public int getAge() {
        return Period.between(
            dateOfBirth,
            LocalDate.now()
        ).getYears();
    }

    public boolean isActive() {
        return status.equalsIgnoreCase("ACTIVE");
    }

    public void deactivate() {
        status = "INACTIVE";
    }
}