package ui;

import model.*;
import service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


// All user
// appear after user run the system
// allow user to enter username and password or register as a new customer
public class LoginFrame extends JFrame {

    private JTextField tfUsername;
    private JPasswordField pfPassword;
    private JButton btnLogin;
    private JButton btnRegister;
    private JLabel btnExit;

    public LoginFrame() {
        initializeUI();    
        
        btnLogin.addActionListener(e -> doLogin());
        btnRegister.addActionListener(e -> new RegisterFrame().setVisible(true));
        // allow user to press enter to log in
        getRootPane().setDefaultButton(btnLogin);
    }
    
    private void initializeUI() {
        setTitle("APU ASC - Automotive Service Centre");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        setResizable(false); // lock window size
        setLayout(null);

        // left panel
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(new Color(30, 40, 55));
        leftPanel.setBounds(0, 0, 420, 650);
        leftPanel.setLayout(null);
        
        // logo
        JPanel logoBox = new JPanel(new BorderLayout());
        logoBox.setBackground(new Color(220, 60, 60));
        logoBox.setBounds(40, 50, 40, 40);
        JLabel lblA = new JLabel("A", SwingConstants.CENTER);
        lblA.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblA.setForeground(Color.WHITE);
        logoBox.add(lblA, BorderLayout.CENTER);
        leftPanel.add(logoBox);

        // title
        JLabel lblBrandMain = new JLabel("APU - ASC");
        lblBrandMain.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblBrandMain.setForeground(Color.WHITE);
        lblBrandMain.setBounds(95, 50, 200, 20);
        leftPanel.add(lblBrandMain);
        
        JLabel lblBrandSub = new JLabel("AUTOMOTIVE SERVICE CENTRE");
        lblBrandSub.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblBrandSub.setForeground(new Color(150, 160, 170));
        lblBrandSub.setBounds(95, 70, 200, 15);
        leftPanel.add(lblBrandSub);

        // text
        JLabel lblHero = new JLabel("<html>Service done right,<br>every single time.</html>");
        lblHero.setFont(new Font("Serif", Font.BOLD, 38)); // Serif to match the classic look
        lblHero.setForeground(Color.WHITE);
        lblHero.setBounds(40, 200, 350, 100);
        leftPanel.add(lblHero);
        
        // yellow line
        JPanel yellowLine = new JPanel();
        yellowLine.setBackground(new Color(240, 200, 80));
        yellowLine.setBounds(40, 310, 45, 4);
        leftPanel.add(yellowLine);

        // subtext
        JLabel lblHeroSub = new JLabel("<html>Manage appointments, payments, and inspections —<br>all in one place.</html>");
        lblHeroSub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblHeroSub.setForeground(new Color(200, 210, 220));
        lblHeroSub.setBounds(40, 330, 350, 50);
        leftPanel.add(lblHeroSub);

        // badge and ads
        leftPanel.add(createBadge("⬅ 60-min Express", 40, 410, 110));
        leftPanel.add(createBadge("✓ Trusted pros", 160, 410, 100));
        leftPanel.add(createBadge("⭐ 500+ happy drivers", 270, 410, 130));

        // footer
        JLabel lblFooter = new JLabel("© APU - ASC 2026 • All rights reserved");
        lblFooter.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblFooter.setForeground(new Color(150, 160, 170));
        lblFooter.setBounds(40, 580, 300, 20);
        leftPanel.add(lblFooter);

        add(leftPanel);

        // right panel
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBounds(420, 0, 530, 650);
        rightPanel.setLayout(null);

        JLabel lblWelcome = new JLabel("Welcome back");
        lblWelcome.setFont(new Font("SansSerif", Font.BOLD, 32));
        lblWelcome.setForeground(new Color(20, 25, 35));
        lblWelcome.setBounds(85, 90, 360, 40);
        rightPanel.add(lblWelcome);

        JLabel lblSign = new JLabel("Sign in to access your dashboard.");
        lblSign.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lblSign.setForeground(Color.GRAY);
        lblSign.setBounds(85, 135, 360, 20);
        rightPanel.add(lblSign);

        // username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblUser.setForeground(Color.DARK_GRAY);
        lblUser.setBounds(85, 200, 360, 20);
        rightPanel.add(lblUser);

        tfUsername = new JTextField();
        tfUsername.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tfUsername.setBounds(85, 225, 360, 45);
        // Gives it a modern padded look with a light grey border
        tfUsername.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(200, 200, 200)), new EmptyBorder(5, 15, 5, 15)));
        rightPanel.add(tfUsername);

        // password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPass.setForeground(Color.DARK_GRAY);
        lblPass.setBounds(85, 290, 360, 20);
        rightPanel.add(lblPass);

        pfPassword = new JPasswordField();
        pfPassword.setFont(new Font("SansSerif", Font.PLAIN, 14));
        pfPassword.setBounds(85, 315, 360, 45);
        pfPassword.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(200, 200, 200)), new EmptyBorder(5, 15, 5, 15)));
        rightPanel.add(pfPassword);

        // login button
        btnLogin = new JButton("Sign In →");
        btnLogin.setBounds(85, 395, 360, 45);
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLogin.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnLogin.setBackground(new Color(30, 40, 55));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rightPanel.add(btnLogin);

        // or
        JLabel lblOr = new JLabel("OR", SwingConstants.CENTER);
        lblOr.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblOr.setForeground(Color.LIGHT_GRAY);
        lblOr.setBounds(85, 455, 360, 20);
        rightPanel.add(lblOr);
        
        JPanel line1 = new JPanel(); line1.setBackground(new Color(230, 230, 230)); line1.setBounds(85, 465, 160, 1); rightPanel.add(line1);
        JPanel line2 = new JPanel(); line2.setBackground(new Color(230, 230, 230)); line2.setBounds(285, 465, 160, 1); rightPanel.add(line2);

        // register
        btnRegister = new JButton("Register as a new customer");
        btnRegister.setBounds(85, 490, 360, 45);
        btnRegister.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnRegister.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnRegister.setBackground(Color.WHITE);
        btnRegister.setForeground(Color.DARK_GRAY);
        btnRegister.setBorder(new LineBorder(Color.LIGHT_GRAY));
        btnRegister.setFocusPainted(false);
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rightPanel.add(btnRegister);

        // footer and exit
        JLabel lblHelp = new JLabel("Staff accounts are created by manager. Need access?");
        lblHelp.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblHelp.setForeground(Color.GRAY);
        lblHelp.setBounds(85, 570, 280, 20);
        rightPanel.add(lblHelp);

        btnExit = new JLabel("<html><u>Exit application</u></html>");
        btnExit.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnExit.setForeground(new Color(150, 160, 170));
        btnExit.setBounds(370, 570, 100, 20);
        btnExit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExit.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { System.exit(0); }
        });
        rightPanel.add(btnExit);

        add(rightPanel);
    }

    // badge on the left panel
    private JPanel createBadge(String text, int x, int y, int width) {
        JPanel badge = new JPanel(new BorderLayout());
        badge.setBackground(new Color(50, 65, 85));
        badge.setBounds(x, y, width, 25);
        
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(Color.WHITE);
        badge.add(lbl, BorderLayout.CENTER);
        
        return badge;
    }

    // open correct dashboard for user
    private void doLogin() {
        String user = tfUsername.getText().trim();
        String pass = new String(pfPassword.getPassword());
        
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your username and password.", "Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        User u = AuthService.login(user, pass);
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            pfPassword.setText("");
            return;
        }
        
        openDashboard(u);
        dispose();
    }

    // open user dashboard based on their role
    private void openDashboard(User u) {
        switch (u.getRole()) {
            case "MANAGER":
                new ManagerDashboard((model.Manager) u).setVisible(true); break;
            case "COUNTER_STAFF":
                new CounterStaffDashboard((model.CounterStaff) u).setVisible(true); break;
            case "TECHNICIAN":
                new TechnicianDashboard((model.Technician) u).setVisible(true); break;
            case "CUSTOMER":
                new CustomerDashboard((model.Customer) u).setVisible(true); break;
            default:
                JOptionPane.showMessageDialog(this, "Unknown role: " + u.getRole(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}