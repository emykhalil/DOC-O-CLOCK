/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author Lenovo
 */
public class Department {

    private String departmentId;
    private String departmentName;
    private String description;

    public Department(String departmentId,
                      String departmentName,
                      String description) {

        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.description = description;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public String getDescription() {
        return description;
    }
}