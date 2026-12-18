package service;

import model.User;
import model.Customer;

// handle authentication logic
public class AuthService {

    // check the username first then verifies the password
    // then open the dashboard for the user
    public static User login(String username, String password) {
        if (username == null || password == null) return null;
        User u = UserService.findByUsername(username.trim());
        if (u != null && u.checkCredentials(username.trim(), password)) {
            return u;
        }
        return null;
    }

    // validation block to protect the system from wrong format registration
    public static String registerCustomer(String username, String password,
                                          String name, String email, String phone, String cars) {
        String n = name != null ? name.trim() : "";
        String u = username != null ? username.trim() : "";
        String p = password != null ? password : "";
        String em = email != null ? email.trim() : "";
        String ph = phone != null ? phone.trim() : "";
        String c = cars != null ? cars.trim() : "";

        if (n.isEmpty()) {
            return "Full Name cannot be empty.";
        }
        if (u.length() < 3) {
            return "Username must be at least 3 characters long.";
        }
        if (p.length() < 4) {
            return "Password must be at least 4 characters long.";
        }
        if (em.isEmpty() || !em.contains("@") || !em.contains(".")) {
            return "Please enter a valid email address (e.g., user@example.com).";
        }
        if (ph.isEmpty() || !ph.matches("^[0-9\\-\\+ ]{9,15}$")) {
            return "Please enter a valid contact number (e.g., 012-3456789).";
        }
        
        if (c.isEmpty()) {
            return "You must register at least one Car Plate.";
        }

        // prevent | from breaking the text file column
        if (u.contains("|") || p.contains("|") || n.contains("|") 
                || em.contains("|") || ph.contains("|") || c.contains("|")) {
            return "The '|' character is not allowed.";
        }
        
        // Check if username already exists
        if (UserService.findByUsername(u) != null) {
            return "Username already exists.";
        }
        
        // then generates the ID and safely adds them to the file
        String id = UserService.generateNewId("CUSTOMER");
        
        UserService.addUser(new Customer(id, u, p, n, em, ph, c));
        
        return null; // Return null means no errors, success!
    }
}