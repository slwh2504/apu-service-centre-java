package ui;

import model.CounterStaff;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Staff
// the sidebar for staff
public class CounterStaffDashboard extends JFrame {
    private final CounterStaff me;
    private CardLayout cardLayout;
    private JPanel rightContentPanel;
    private JLabel lblName;

    public CounterStaffDashboard(CounterStaff me) {
        this.me = me;
        initializeUI();
    }

    // call after edit profile then refresh the name
    public void refreshDashboardHeaders() {
        lblName.setText(me.getName());
    }

    private void initializeUI() {
        setTitle("APU ASC - Counter Staff Portal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 750);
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
        
        JLabel lblRole = new JLabel("COUNTER STAFF");
        lblRole.setForeground(new Color(150, 160, 170));
        lblRole.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblRole.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblRole);
        
        sidebar.add(Box.createRigidArea(new Dimension(0, 40)));

        JButton btnAppointments = createSidebarButton("📅 Appointments");
        JButton btnPayments = createSidebarButton("💰 Collect Payments");
        JButton btnCustomers = createSidebarButton("👥 Manage Customers");
        JButton btnReminders = createSidebarButton("🔔 Reminders");
        JButton btnProfile = createSidebarButton("👤 My Profile");
        JButton btnLogout = createSidebarButton("🚪 Logout");

        sidebar.add(btnAppointments);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(btnPayments);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(btnCustomers);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(btnReminders);
        
        sidebar.add(Box.createVerticalGlue()); 
        sidebar.add(btnProfile);
        sidebar.add(btnLogout);
        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        rightContentPanel = new JPanel(cardLayout);

        rightContentPanel.add(new AppointmentsPanel(me), "APPOINTMENTS");
        rightContentPanel.add(new PaymentsPanel(), "PAYMENTS");
        rightContentPanel.add(new ManageCustomersPanel(), "CUSTOMERS");
        rightContentPanel.add(new ReminderPanel(), "REMINDERS");
        rightContentPanel.add(new ProfilePanel(me, this::refreshDashboardHeaders), "PROFILE");

        add(rightContentPanel, BorderLayout.CENTER);

        // action to switch cards
        btnAppointments.addActionListener(e -> cardLayout.show(rightContentPanel, "APPOINTMENTS"));
        btnPayments.addActionListener(e -> cardLayout.show(rightContentPanel, "PAYMENTS"));
        btnCustomers.addActionListener(e -> cardLayout.show(rightContentPanel, "CUSTOMERS"));
        btnReminders.addActionListener(e -> cardLayout.show(rightContentPanel, "REMINDERS"));
        btnProfile.addActionListener(e -> cardLayout.show(rightContentPanel, "PROFILE"));
        btnLogout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
    }

    // make the sidebar with hover effect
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