package model;

// represent a staff user in system
// this inherit from user class
// this determines what dashboard they go after login
//same with manager and customer and technician
public class CounterStaff extends User {
    public CounterStaff(String userId, String username, String password,
                        String name, String email, String phone) {
        super(userId, username, password, name, email, phone);
    }
    
    // returning the specific role name for permission checks
    @Override
    public String getRole() { return "COUNTER_STAFF"; }
}