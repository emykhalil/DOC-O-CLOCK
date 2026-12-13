/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

import finalproject.filehandling.*;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author belal khaled
 */
public class PatientManager {

    private List<Patient> patients;
    private FileHandler fileHandler;

    public PatientManager(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        patients = new ArrayList<>();
    }

    public void loadFromFile() {
        patients = fileHandler.loadPatients();
    }

    public Patient findById(String id) {
        for (Patient p : patients) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    private String nextId() {
        return "P-" + (1001 + patients.size());
    }

    private boolean isValidName(String name) {
        if (name != null && !name.isBlank() && name.length() >= 2 && name.length() <= 100) {
            for (int i = 0; i < name.length(); i++) {
                if (!Character.isLetter(name.charAt(i)) && name.charAt(i) != ' ') {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    private boolean isValidPhone(String phone) {
        if (phone != null && !phone.isBlank() && phone.length() == 11 && phone.startsWith("01")) {
            for (int i = 0; i < phone.length(); i++) {
                if (!Character.isDigit(phone.charAt(i))) {
                    return false;
                }
            }
            return true;
        }
        return false;

    }

    private boolean isValidDate(LocalDate dob) {
        if (dob != null && !dob.isAfter(LocalDate.now()) && !dob.isBefore(LocalDate.now().minusYears(130))) {
            return true;
        }
        return false;

    }

    private boolean isValidAddress(String address) {
        boolean foundletter = false;
        if (address != null && !address.isBlank() && address.length() >= 5 && address.length() <= 200) {
            for (int i = 0; i < address.length(); i++) {
                if (Character.isLetter(address.charAt(i))) {
                    foundletter = true;
                }

            }
            return foundletter;
        }
        return false;
    }

    private String validate(String name, String phone, String address, LocalDate dob, String emergencyContact) {
        if (!isValidName(name)) {
            return "Name must be 2-100 letters and spaces only";
        } else if (!isValidPhone(phone)) {
            return "Phone must be 11 digits starting with 01";
        } else if (!isValidAddress(address)) {
            return "Address must contain 1 letter and between 5-200 characters";
        } else if (!isValidDate(dob)) {
            return "Birth date can't be empty, in the future, or more than 130 years ago";
        } else if (!isValidPhone(emergencyContact)) {
            return "Emergency contact must be 11 digits starting with 01";
        } else {
            return "";
        }
    }

    public String registerPatient(String fullName, String phone, String address, LocalDate dob, String emergencyContact) {
        String error = validate(fullName, phone, address, dob, emergencyContact);
        if (!error.isEmpty()) {
            return error;
        }
        for (Patient p : patients) {
            if (p.getFullName().equalsIgnoreCase(fullName)
                    && dob.equals(p.getDateOfBirth())
                    && p.getPhone().equals(phone)) {
                return "This patient is already registered";
            }
        }
        Patient pa = new Patient(nextId(), fullName, phone, address, dob, emergencyContact, "ACTIVE");
        patients.add(pa);
        if (!fileHandler.savePatients(patients)) {
    patients.remove(pa);
    return "Could not save. Please try again";
}
return "";

    }

    public String updatePatient(String id, String fullName, String phone, String address, String emergencyContact) {
        Patient p = findById(id);
        if (p == null) {
            return "Patient not found";
        }
        String error = validate(fullName, phone, address, p.getDateOfBirth(), emergencyContact);
        if (!error.isEmpty()) {
            return error;
        }
        p.setFullName(fullName);
        p.setPhone(phone);
        p.setAddress(address);
        p.setEmergencyContact(emergencyContact);
     if (!fileHandler.savePatients(patients)) {
    return "Could not save. Please try again";
}
return "";
    }

    public String deactivatePatient(String id) {
        Patient p = findById(id);
        if (p == null) {
            return "Patient not found";
        }
        if (!p.isActive()) {
            return "Patient is already inactive";
        }
        p.deactivate();
     if (!fileHandler.savePatients(patients)) {
    return "Could not save. Please try again";
}
return "";
    }

    public List<Patient> searchByName(String text) {
        if (text == null || text.isBlank()) {
            return getAll();
        }
        List<Patient> result = new ArrayList<>();
        String t = text.toLowerCase();
        for (Patient p : patients) {
            if (p.getFullName().toLowerCase().contains(t)) {
                result.add(p);
            }
        }
        return result;
    }

    public List<Patient> searchById(String text) {
        if (text == null || text.isBlank()) {
            return getAll();
        }
        List<Patient> result = new ArrayList<>();
        String t = text.toLowerCase();
        for (Patient p : patients) {
            if (p.getId().toLowerCase().contains(t)) {
                result.add(p);
            }
        }
        return result;
    }

    public List<Patient> searchByPhone(String text) {
        if (text == null || text.isBlank()) {
            return getAll();
        }
        List<Patient> result = new ArrayList<>();
        String t = text.toLowerCase();
        for (Patient p : patients) {
            if (p.getPhone().toLowerCase().contains(t)) {
                result.add(p);
            }
        }
        return result;
    }

    public List<Patient> getAll() {
        return new ArrayList<>(patients);
    }

    public int countPatients() {
        return patients.size();
    }
}