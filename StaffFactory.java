/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

/**
 *
 * @author belal khaled
 */
public class StaffFactory {
  public Staff createStaff(Role role, String id, String fullName, String username, String password, boolean active)
    {if (role == Role.DOCTOR){return new Doctor(id, fullName, username, password, active);}
    else if(role==Role.ACCOUNTANT){return new Accountant(id,fullName,username,password,active);}
    else if(role==Role.ADMIN){ return new Admin(id,fullName,username,password,active);         }
    else if(role == Role.PHARMACIST){   return new Pharmacist(id,fullName,username,password,active);    }
    else if(role == Role.RECEPTIONIST){  return new Receptionist(id,fullName,username,password,active);   }
    else return null;
    }
  
}
