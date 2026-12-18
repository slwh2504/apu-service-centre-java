package ui;

import model.Technician;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


// Technician
// the sidebar of technician
public class TechnicianDashboard extends JFrame {
    private final Technician me;
    private CardLayout cardLayout;
    private JPanel rightContentPanel;
    private JLabel lblName;

    public TechnicianDashboard(Technician me) {
        this.me = me;
        initializeUI();
    }

    public void refreshDashboardHeaders() {
        lblName.setText(me.getName());
    }

    private void initializeUI() {
        setTitle("APU ASC - Technician Portal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 800); 
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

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
        
        JLabel lblRole = new JLabel("TECHNICIAN");
        lblRole.setForeground(new Color(150, 160, 170));
        lblRole.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblRole.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblRole);
        
        sidebar.add(Box.createRigidArea(new Dimension(0, 40)));

        JButton btnHome = createSidebarButton("🏠 Dashboard");
        JButton btnAssignments = createSidebarButton("⑂ My Assignments");
        JButton btnInspection = createSidebarButton("📋 Inspection Forms");
        JButton btnIssue = createSidebarButton("⚠ Issue / Help");
        JButton btnProfile = createSidebarButton("👤 My Profile");
        JButton btnLogout = createSidebarButton("🚪 Logout");

        sidebar.add(btnHome);
        sidebar.add(btnAssignments);
        sidebar.add(btnInspection);
        sidebar.add(btnIssue);
        
        sidebar.add(Box.createVerticalGlue()); 
        sidebar.add(btnProfile);
        sidebar.add(btnLogout);
        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        rightContentPanel = new JPanel(cardLayout);

        InspectionPanel inspectionPanel = new InspectionPanel(me, () -> cardLayout.show(rightContentPanel, "ASSIGNMENTS"));
        AssignmentsPanel assignmentsPanel = new AssignmentsPanel(me, appt -> {
            inspectionPanel.loadAppointment(appt);
            cardLayout.show(rightContentPanel, "INSPECTION");
        });

        rightContentPanel.add(new TechnicianHomePanel(me, page -> cardLayout.show(rightContentPanel, page)), "HOME");
        rightContentPanel.add(assignmentsPanel, "ASSIGNMENTS");
        rightContentPanel.add(inspectionPanel, "INSPECTION");
        
        rightContentPanel.add(new IssueHelpPanel(me), "ISSUE");
        
        rightContentPanel.add(new ProfilePanel(me, this::refreshDashboardHeaders), "PROFILE");

        add(rightContentPanel, BorderLayout.CENTER);

        btnHome.addActionListener(e -> cardLayout.show(rightContentPanel, "HOME"));
        btnAssignments.addActionListener(e -> cardLayout.show(rightContentPanel, "ASSIGNMENTS"));
        btnInspection.addActionListener(e -> cardLayout.show(rightContentPanel, "INSPECTION"));
        btnIssue.addActionListener(e -> cardLayout.show(rightContentPanel, "ISSUE"));
        btnProfile.addActionListener(e -> cardLayout.show(rightContentPanel, "PROFILE"));
        btnLogout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(210, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setBackground(new Color(30, 40, 55)); btn.setForeground(Color.WHITE);           
        btn.setFont(new Font("SansSerif", Font.PLAIN, 15));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) { btn.setBackground(new Color(50, 65, 85)); btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); }
            public void mouseExited(MouseEvent evt) { btn.setBackground(new Color(30, 40, 55)); }
        });
        return btn;
    }
}