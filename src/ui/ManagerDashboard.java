package ui;

import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


// Manager
// the sidebar of manager
public class ManagerDashboard extends JFrame {

    private final User me;
    private CardLayout cardLayout;
    private JPanel rightContentPanel;

    private JLabel lblName; 

    private ManagerHomePanel panelDashboard; 
    
    private JPanel panelManageUsers;
    private JPanel panelSetPrices;
    private JPanel panelViewFeedback;
    private JPanel panelSystemReports;
    private JPanel panelPerformance;
    
    private JPanel panelIssues; 
    
    private JPanel panelProfile;

    // refresh after editing profile
    public ManagerDashboard(User me) {
        this.me = me;
        initializeUI();
    }

    public void refreshDashboardHeaders() {
        lblName.setText(me.getName());           
        panelDashboard.refreshProfileData();     
    }

    private void initializeUI() {
        setTitle("Manager Control Center");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // left sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(30, 40, 55));
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        lblName = new JLabel(me.getName());
        lblName.setForeground(Color.WHITE);
        lblName.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblName.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblName);
        
        JLabel lblRole = new JLabel(me.getRole());
        lblRole.setForeground(new Color(150, 160, 170));
        lblRole.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblRole.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblRole);
        
        sidebar.add(Box.createRigidArea(new Dimension(0, 40)));

        JButton btnDashboard = createSidebarButton("🏠 Dashboard");
        JButton btnUsers = createSidebarButton("👥 Manage Users");
        JButton btnPrices = createSidebarButton("📄 Set Prices");
        JButton btnFeedback = createSidebarButton("💬 View Feedback");
        JButton btnReports = createSidebarButton("📊 System Reports");
        JButton btnPerformance = createSidebarButton("📈 Performance Monitor");
        
        JButton btnIssues = createSidebarButton("⚠ Tech Requests"); 
        
        JButton btnProfile = createSidebarButton("👤 My Profile"); 
        JButton btnLogout = createSidebarButton("🚪 Logout");

        sidebar.add(btnDashboard);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(btnUsers);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(btnPrices);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(btnFeedback);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(btnReports);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(btnPerformance);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        
        sidebar.add(btnIssues); 
        
        sidebar.add(Box.createVerticalGlue()); 
        sidebar.add(btnProfile);
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        // right side
        cardLayout = new CardLayout();
        rightContentPanel = new JPanel(cardLayout);

        panelDashboard = new ManagerHomePanel(me, page -> cardLayout.show(rightContentPanel, page)); 
        
        panelManageUsers = new ManageUsersPanel(me); 
        panelSetPrices = new SetPricesPanel(me);
        panelViewFeedback = new ViewFeedbackPanel(me);
        panelSystemReports = new SystemReportsPanel(me);
        panelPerformance = new PerformanceMonitorPanel(me);
        
        panelIssues = new ManagerIssuesPanel(); 
        
        panelProfile = new ProfilePanel(me, this::refreshDashboardHeaders);

        rightContentPanel.add(panelDashboard, "DASHBOARD");
        rightContentPanel.add(panelManageUsers, "USERS");
        rightContentPanel.add(panelSetPrices, "PRICES");
        rightContentPanel.add(panelViewFeedback, "FEEDBACK");
        rightContentPanel.add(panelSystemReports, "REPORTS");
        rightContentPanel.add(panelPerformance, "PERFORMANCE");
        
        rightContentPanel.add(panelIssues, "ISSUES"); 
        
        rightContentPanel.add(panelProfile, "PROFILE");

        add(rightContentPanel, BorderLayout.CENTER);

        // action to switch cards
        btnDashboard.addActionListener(e -> cardLayout.show(rightContentPanel, "DASHBOARD"));
        btnUsers.addActionListener(e -> cardLayout.show(rightContentPanel, "USERS"));
        btnPrices.addActionListener(e -> cardLayout.show(rightContentPanel, "PRICES"));
        btnFeedback.addActionListener(e -> cardLayout.show(rightContentPanel, "FEEDBACK"));
        btnReports.addActionListener(e -> cardLayout.show(rightContentPanel, "REPORTS"));
        btnPerformance.addActionListener(e -> cardLayout.show(rightContentPanel, "PERFORMANCE"));

        btnIssues.addActionListener(e -> {
            cardLayout.show(rightContentPanel, "ISSUES");
        }); 
        
        btnProfile.addActionListener(e -> cardLayout.show(rightContentPanel, "PROFILE"));
        
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    // deisgn sidebar button with hover effect
    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(210, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(30, 40, 55)); 
        btn.setForeground(Color.WHITE);           
        btn.setFont(new Font("SansSerif", Font.PLAIN, 15));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btn.setBackground(new Color(50, 65, 85)); 
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent evt) {
                btn.setBackground(new Color(30, 40, 55)); 
            }
        });
        return btn;
    }
}