/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */

public abstract class Staff extends Person {

    private String username;
    private String password;
    private boolean active;

    public Staff(String id, String fullName,
                 String username, String password,
                 boolean active) {

        super(id, fullName);

        this.username = username;
        this.password = password;
        this.active = active;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

    public void changePassword(String newPass) {
        this.password = newPass;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public abstract Role getRole();


public boolean hasPermission(Permission p) {
    return isActive() && getRole().hasPermission(p);
}
}