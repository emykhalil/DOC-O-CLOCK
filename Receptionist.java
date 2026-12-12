/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */
public class Receptionist extends Staff {

    public Receptionist(String id, String fullName,
                        String username, String password,
                        boolean active) {

        super(id, fullName, username, password, active);
    }

    @Override
    public Role getRole() {
        return Role.RECEPTIONIST;
    }
}