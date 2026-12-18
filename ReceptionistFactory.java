/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author belal khaled
 */
public class ReceptionistFactory extends StaffFactory {

    @Override
    public Staff createStaff(String id, String fullName, String username, String password, boolean active) {
        return new Receptionist(id, fullName, username, password, active);
    }
}
