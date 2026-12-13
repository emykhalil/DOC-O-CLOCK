/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

import finalproject.filehandling.*;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalTime;

/**
 *
 * @author belal khaled
 */
public class StaffManager {

    private List<Staff> staff;
    private List<Department> departments;
    private FileHandler fileHandler;
    private StaffFactory factory;

    public StaffManager(FileHandler fileHandler, StaffFactory factory) {
        this.fileHandler = fileHandler;
        this.factory = factory;
        staff = new ArrayList<>();
        departments = new ArrayList<>();
    }

    public void loadFromFile() {
        staff = fileHandler.loadStaff();
        departments = fileHandler.loadDepartments();

    }

    public Staff login(String username, String password) {
        for (Staff s : staff) {
            if (s.getUsername().equals(username) && s.checkPassword(password) && s.isActive()) {
                return s;
            }
        }

        return null;
    }

    private String nextStaffId() {
        int n = staff.size() + 1;
        if (n < 10) {
            return "STF-0" + n;
        } else {
            return "STF-" + n;
        }

    }

    private boolean isUsernameTaken(String username) {
        for (Staff s : staff) {
            if (s.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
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

    private boolean isValidUsername(String username) {
        boolean hasLetter = false;
        if (username != null && !username.isBlank() && username.length() >= 3 && username.length() <= 20) {
            for (int i = 0; i < username.length(); i++) {
                char c = username.charAt(i);
                if (!Character.isLetterOrDigit(c) && c != '_') {
                    return false;
                }
                if (Character.isLetter(c)) {
                    hasLetter = true;
                }
            }
            return hasLetter;

        }
        return false;
    }

    private boolean isValidPassword(String password) {
        if (password != null && !password.contains(" ") && password.length() >= 6 && password.length() <= 30) {
            return true;
        }
        return false;
    }

    private String validateStaff(String fullName, String username, String password) {
        if (!isValidName(fullName)) {
            return "Name must be 2-100 letters and spaces only";
        } else if (!isValidUsername(username)) {
            return "Username must be 3-20 letters, digits or _  (at least one letter)";
        } else if (isUsernameTaken(username)) {
            return "Username is already taken";
        } else if (!isValidPassword(password)) {
            return "Password must be 6-30 characters with no spaces";
        } else {
            return "";
        }
    }

    public String addStaff(Role role, String fullName, String username, String password) {
        if (role == null) {
            return "Please choose a role";
        } else if (role == Role.DOCTOR) {
            return "Use Add Doctor for doctors";
        }
        String error = validateStaff(fullName, username, password);
        if (!error.isEmpty()) {
            return error;
        }
        Staff s = factory.createStaff(role, nextStaffId(), fullName, username, password, true);
        staff.add(s);
        if (!fileHandler.saveStaff(staff)) {
            staff.remove(s);
            return "Could not save. Please try again";
        }
        return "";

    }

    public Department findDepartment(String id) {
        for (Department d : departments) {
            if (d.getDepartmentId().equals(id)) {
                return d;
            }
        }
        return null;
    }

    private String validateDoctor(String specialty, double fee, int slotMinutes, String departmentId, LocalTime workStart, LocalTime workEnd) {
        if (specialty == null) {
            return "Specialty is required";
        } else if (specialty.isBlank()) {
            return "Specialty is required";
        } else if (fee <= 0) {
            return "Fee must be more than 0";
        } else if (slotMinutes < 5 || slotMinutes > 120) {
            return "Slot length must be 5-120 minutes";
        } else if (findDepartment(departmentId) == null) {
            return "Department not found";
        } else if (workStart == null || workEnd == null) {
            return "Working hours are required";
        } else if (!workStart.isBefore(workEnd)) {
            return "Start time must be before end time";
        }
        return "";

    }

    public String addDoctor(String fullName, String username, String password, String specialty, double fee, int slotMinutes, String departmentId, LocalTime workStart, LocalTime workEnd) {
        String error = validateStaff(fullName, username, password);
        if (!error.isEmpty()) {
            return error;
        }
        error = validateDoctor(specialty, fee, slotMinutes, departmentId, workStart, workEnd);
        if (!error.isEmpty()) {
            return error;
        }
        Staff s = factory.createStaff(Role.DOCTOR, nextStaffId(), fullName, username, password, true);
        Doctor d = (Doctor) s;
        d.setSpecialty(specialty);
        d.setConsultationFee(fee);
        d.setSlotMinutes(slotMinutes);
        d.setDepartmentId(departmentId);
        d.setWorkStart(workStart);
        d.setWorkEnd(workEnd);
        staff.add(d);
        if (!fileHandler.saveStaff(staff)) {
            staff.remove(d);
            return "Could not save. Please try again";
        }
        return "";
    }

    public Staff findStaff(String id) {
        for (Staff s : staff) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        return null;
    }

    public Doctor findDoctor(String id) {
        Staff s = findStaff(id);
        if (s instanceof Doctor) {
            return (Doctor) s;
        } else {
            return null;
        }

    }

    public String updateDoctor(String id, String specialty, double fee, int slotMinutes, LocalTime workStart, LocalTime workEnd) {
        Doctor d = findDoctor(id);
        if (d == null) {
            return "Doctor not found";
        }
        String error = validateDoctor(specialty, fee, slotMinutes, d.getDepartmentId(), workStart, workEnd);
        if (!error.isEmpty()) {
            return error;
        }
        d.setSpecialty(specialty);
        d.setConsultationFee(fee);
        d.setSlotMinutes(slotMinutes);
        d.setWorkStart(workStart);
        d.setWorkEnd(workEnd);
        if (!fileHandler.saveStaff(staff)) {
            return "Could not save. Please try again";
        }
        return "";
    }

    public String deactivateStaff(String id) {
        Staff s = findStaff(id);
        if (s == null) {
            return "Staff member not found";
        }
        if (!s.isActive()) {
            return "Staff member is already inactive";
        }
        if (s.getRole() == Role.ADMIN) {
            int activeAdmins = 0;
            for (Staff x : staff) {
                if (x.getRole() == Role.ADMIN && x.isActive()) {
                    activeAdmins++;
                }
            }
            if (activeAdmins == 1) {
                return "Can't deactivate the last admin";
            }
        }
        s.setActive(false);
        if (!fileHandler.saveStaff(staff)) {
            s.setActive(true);
            return "Could not save. Please try again";
        }
        return "";
    }

    public List<Staff> getAllStaff() {
        return new ArrayList<>(staff);
    }

    public List<Doctor> getActiveDoctors() {
        List<Doctor> result = new ArrayList<>();
        for (Staff s : staff) {
            if (s instanceof Doctor && s.isActive()) {
                result.add((Doctor) s);
            }
        }
        return result;
    }

    public List<Doctor> getDoctorsInDepartment(String departmentId) {
        List<Doctor> result = new ArrayList<>();
        for (Staff s : staff) {
            if (s instanceof Doctor && s.isActive() && departmentId.equals(((Doctor) s).getDepartmentId())) {
                result.add((Doctor) s);
            }
        }
        return result;
    }

    private String nextDepartmentId() {
        int n = departments.size() + 1;
        if (n < 10) {
            return "DEPT-0" + n;
        } else {
            return "DEPT-" + n;
        }
    }

    public String addDepartment(String name, String description) {
        if (name == null || name.isBlank()) {
            return "Department name is required";
        }
        for (Department d : departments) {
            if (d.getDepartmentName().equalsIgnoreCase(name)) {
                return "Department already exists";
            }
        }
        if (description == null) {
            description = "";
        }
        Department d = new Department(nextDepartmentId(), name, description);
        departments.add(d);
        if (!fileHandler.saveDepartments(departments)) {
            departments.remove(d);
            return "Could not save. Please try again";
        }
        return "";
    }

    public List<Department> getDepartments() {
        return new ArrayList<>(departments);
    }
}
