package service;

import model.*;
import java.util.*;

// a bridge between the raw text files and the Java objects
// handle all user from users.txt
public class UserService {

    private static final String FILE = "users.txt";

    // load every user to file,  read each line from txt file
    public static List<User> loadAllUsers() {
        List<User> users = new ArrayList<>();
        for (String line : FileManager.readAllLines(FILE)) {
            User u = parseUser(line);
            if (u != null) users.add(u);
        }
        return users;
    }

    // reads the role column from the text file and decides which specific child class to build
    // return the parent user type so the list can hold all user together
    private static User parseUser(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 7) return null;
        String role = p[6].trim();
        switch (role) {
        case "MANAGER":       return new Manager(p[0], p[1], p[2], p[3], p[4], p[5]);
        case "COUNTER_STAFF": return new CounterStaff(p[0], p[1], p[2], p[3], p[4], p[5]);
        case "TECHNICIAN":    return new Technician(p[0], p[1], p[2], p[3], p[4], p[5]);
        case "CUSTOMER":      
            String cars = p.length > 7 ? p[7] : "";
            return new Customer(p[0], p[1], p[2], p[3], p[4], p[5], cars);
        default:              return null;
        }
    }

    // takes the list and convert them back into string to save
    // overwrite the whole file
    public static void saveAllUsers(List<User> users) {
        List<String> lines = new ArrayList<>();
        for (User u : users) lines.add(u.toFileString());
        FileManager.writeAllLines(FILE, lines);
    }

    // append a new user to the bottom of the text file
    public static void addUser(User user) {
        FileManager.appendLine(FILE, user.toFileString());
    }

    // find user id by looping through the file
    // used when someone edit their profile
    // then replace the old object with the new one
    public static void updateUser(User user) {
        List<User> all = loadAllUsers();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getUserId().equals(user.getUserId())) {
                all.set(i, user);
                saveAllUsers(all);
                return;
            }
        }
    }

    // remove anyone matching the ID before saving the file again
    public static void deleteUser(String userId) {
        List<User> all = loadAllUsers();
        all.removeIf(u -> u.getUserId().equals(userId));
        saveAllUsers(all);
    }

    // loop through the file to search with matching ID
    public static User findById(String userId) {
        for (User u : loadAllUsers()) {
            if (u.getUserId().equals(userId)) return u;
        }
        return null;
    }

    // to check is the logged in username exist in text file
    public static User findByUsername(String username) {
        for (User u : loadAllUsers()) {
            if (u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }

    // filter and return a specific type of user
    public static List<User> findByRole(String role) {
        List<User> out = new ArrayList<>();
        for (User u : loadAllUsers()) {
            if (u.getRole().equals(role)) out.add(u);
        }
        return out;
    }

    // figure out the prefix letter and auto generate ID 
    public static String generateNewId(String role) {
        char prefix;
        switch (role) {
            case "MANAGER":       prefix = 'M'; break;
            case "COUNTER_STAFF": prefix = 'C'; break;
            case "TECHNICIAN":    prefix = 'T'; break;
            case "CUSTOMER":      prefix = 'U'; break;
            default: prefix = 'X';
        }
        int max = 0;
        for (User u : loadAllUsers()) {
            String id = u.getUserId();
            if (!id.isEmpty() && id.charAt(0) == prefix) {
                try {
                    int n = Integer.parseInt(id.substring(1));
                    if (n > max) max = n;
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("%c%03d", prefix, max + 1);
    }

    // combine the name and ID together
    // used for dashboard
    public static String displayName(String userId) {
        User u = findById(userId);
        return u == null ? "[unknown user]" : u.getName() + " (" + u.getUserId() + ")";
    }
    
    
}