package model;

//All same!!!!!
public class Manager extends User {
    
    // the constructor just passes all the details up to the parent User class using the super keyword
    public Manager(String userId, String username, String password,
                   String name, String email, String phone) {
        super(userId, username, password, name, email, phone);
    }
    
    // this overrides the abstract method from the parent class
    // it permanently hardcodes the role to MANAGER so the system always knows what permissions to give
    @Override
    public String getRole() { return "MANAGER"; }
}