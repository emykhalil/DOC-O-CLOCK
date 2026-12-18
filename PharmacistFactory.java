/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author belal khaled
 */
public class PharmacistFactory extends StaffFactory {

    @Override
    public Staff createStaff(String id, String fullName, String username, String password, boolean active) {
        return new Pharmacist(id, fullName, username, password, active);
    }
}
