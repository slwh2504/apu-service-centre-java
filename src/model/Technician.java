package model;

//All same!!!!!
public class Technician extends User {
    public Technician(String userId, String username, String password,
                      String name, String email, String phone) {
        super(userId, username, password, name, email, phone);
    }
    
    @Override
    public String getRole() { return "TECHNICIAN"; }
}