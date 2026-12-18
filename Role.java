/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author belal khaled
 */


public enum Role {
    ADMIN,
    RECEPTIONIST,
    DOCTOR,
    PHARMACIST,
    ACCOUNTANT;

    public boolean hasPermission(Permission p) {
        if (this == ADMIN) {
            return p == Permission.MANAGE_USERS || p == Permission.VIEW_REPORTS;
        } else if (this == RECEPTIONIST) {
            return p == Permission.MANAGE_APPOINTMENTS;
        } else if (this == DOCTOR) {
            return p == Permission.CONSULT;
        } else if (this == PHARMACIST) {
            return p == Permission.DISPENSE;
        } else if (this == ACCOUNTANT) {
            return p == Permission.BILLING || p == Permission.VIEW_REPORTS;
        }
        return false;
    }

    public StaffFactory getFactory() {
        if (this == ADMIN) {
            return new AdminFactory();
        } else if (this == RECEPTIONIST) {
            return new ReceptionistFactory();
        } else if (this == DOCTOR) {
            return new DoctorFactory();
        } else if (this == PHARMACIST) {
            return new PharmacistFactory();
        } else if (this == ACCOUNTANT) {
            return new AccountantFactory();
        }
        return null;
    }
}
