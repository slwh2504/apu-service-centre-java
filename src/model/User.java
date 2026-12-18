package model;


// an abstract parent class for all user
public abstract class User {

    // use protected instead of private or public, so only classes that extend this User class can directly touch these variables
    // this is a core part of Encapsulation to protect the data from being messed up by other files
    protected String userId;
    protected String username;
    protected String password;
    protected String name;
    protected String email;
    protected String phone;

    // this is the main constructor that set up the object when I read from the text file
    // I put it here in the parent class so i don't have to copy paste this exact same code into all 4 user roles
    public User(String userId, String username, String password,
                String name, String email, String phone) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // this abstract method forces every child class to create their own version of getRole
    // this is Polymorphism because calling getRole() will behave differently depending on who the user is
    public abstract String getRole();

    // verify login
    // it checks if the typed username and password match from txt file
    public boolean checkCredentials(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    // this is for saving data to the text file
    // String.join connects all these variables together and put| between them
    public String toFileString() {
        return String.join("|", userId, username, password, name, email, phone, getRole());
    }

    // getter
    // Encapsulation because other classes have to ask permission to see the data
    public String getUserId()   { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName()     { return name; }
    public String getEmail()    { return email; }
    public String getPhone()    { return phone; }

    // setter and filter out bad data before it enters my system
    // check if the username is not completely empty or just filled with spaces
    public void setUsername(String username) {
        if (username != null && !username.trim().isEmpty()) this.username = username.trim();
    }
    // password must be more than 4 letter
    public void setPassword(String password) {
        if (password != null && password.length() >= 4) this.password = password;
    }
    // remove spaces if the user enter double space
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) this.name = name.trim();
    }
    // check the email format (with @ and .)
    public void setEmail(String email) {
        if (email != null && email.contains("@")) this.email = email.trim();
    }
    // check the phone number format
    public void setPhone(String phone) {
        if (phone != null && phone.matches("[0-9 +-]{6,}")) this.phone = phone.trim();
    }

    // override
    // when I put a User object inside a JComboBox then call this method to display the text
    // if not the combo box would just show random memory codes
    @Override
    public String toString() {
        return getRole() + " [" + userId + "] " + name + " (" + username + ")";
    }
}