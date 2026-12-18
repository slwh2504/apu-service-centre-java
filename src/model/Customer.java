package model;

//represent a customer user in system
//this inherit from user class
//this determines what dashboard they go after login
// saves my tyopefrom typing out the username and password variables all over again
public class Customer extends User {
	private String registeredCars;
    // pass the data to the parent class to handle the actual assignment
    public Customer(String userId, String username, String password,
                    String name, String email, String phone) {
        super(userId, username, password, name, email, phone);
        this.registeredCars = "";
    }
    
    public Customer(String userId, String username, String password,
            String name, String email, String phone, String registeredCars) { super(userId, username, password, name, email, phone); 
            this.registeredCars = registeredCars == null ? "" : registeredCars;
                        }
    
    public String getRegisteredCars() { return registeredCars; }
    public void setRegisteredCars(String cars) { this.registeredCars = cars; }
    
    // specifically returning CUSTOMER so the login screen knows to open the customer dashboard
    @Override
    public String getRole() { return "CUSTOMER"; }
    
    @Override
    public String toFileString() {
        return super.toFileString() + "|" + registeredCars;
    }
}