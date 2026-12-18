import service.UserService;
import ui.LoginFrame;

import javax.swing.*;

public class Main {
	
	//Entry point of the whole system

    public static void main(String[] args) {
        // trying to make the UI look like normal windows style instead of the old java look
        // just ignore if it fails
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        // calling this method to make sure there is at least one admin account to login
        seedDefaults();

        // opening the first login screen for the user
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    private static void seedDefaults() {
        // checking if the users text file is totally empty
        if (UserService.loadAllUsers().isEmpty()) {
            // creating a default manager account so I don't get locked out from my own system
            UserService.addUser(new model.Manager(
                    "M001", "admin", "admin1234",
                    "Default Manager", "admin@apu.edu.my", "0123456789"));
            // just print to console so I know the account is ready
            System.out.println("Seeded default manager: admin / admin1234");
        }
    }
}