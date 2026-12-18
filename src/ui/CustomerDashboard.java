package ui;

import model.Customer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


// Customer
// the sidebar for customer
public class CustomerDashboard extends JFrame {

    private final Customer me;

    private CardLayout cardLayout;
    private JPanel rightContentPanel;

    private JPanel panelHome; 
    private JPanel panelHistory;
    private JPanel panelFeedback;
    private JPanel panelRecommend;
    private JPanel panelProfile;

    private JLabel lblWelcomeSide;

    public CustomerDashboard(Customer me) {
        this.me = me;
        initializeUI();
    }

    // refresh sidebar name after edit profile name
    public void refreshDashboardHeaders() {
        lblWelcomeSide.setText("Hi, " + me.getName());
    }

    private void initializeUI() {
        setTitle("Customer Service Portal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        setSize(950, 700); 
        setLocationRelativeTo(null);
        
        // set the window to maximed fullscreen
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(30, 40, 55));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        lblWelcomeSide = new JLabel("Hi, " + me.getName());
        lblWelcomeSide.setForeground(Color.WHITE);
        lblWelcomeSide.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblWelcomeSide.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblWelcomeSide);
        
        JLabel lblRoleSide = new JLabel(me.getRole());
        lblRoleSide.setForeground(new Color(150, 160, 170));
        lblRoleSide.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblRoleSide.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblRoleSide);
        
        sidebar.add(Box.createRigidArea(new Dimension(0, 40)));

        JButton btnHome = createSidebarButton("🏠 Home");
        JButton btnRecommend = createSidebarButton("⭐ My Maintenance");
        JButton btnHistory = createSidebarButton("📜 Service History");
        JButton btnFeedback = createSidebarButton("💬 Feedback");
        JButton btnProfile = createSidebarButton("👤 My Profile");
        JButton btnLogout = createSidebarButton("🚪 Logout");

        sidebar.add(btnHome);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnRecommend);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnHistory);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnFeedback);
        
        sidebar.add(Box.createVerticalGlue()); 
        sidebar.add(btnProfile);
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        rightContentPanel = new JPanel(cardLayout);

        panelHome = new CustomerHomePanel(me, page -> cardLayout.show(rightContentPanel, page));

        panelRecommend = new RecommendationFrame(me); 
        panelHistory = new HistoryPanel(me); 
        panelFeedback = new FeedbackPanel(me);
        
        panelProfile = new ProfilePanel(me, this::refreshDashboardHeaders); 
        
        rightContentPanel.add(panelHome, "HOME");
        rightContentPanel.add(panelRecommend, "RECOMMEND");
        rightContentPanel.add(panelHistory, "HISTORY");
        rightContentPanel.add(panelFeedback, "FEEDBACK");
        rightContentPanel.add(panelProfile, "PROFILE");

        add(rightContentPanel, BorderLayout.CENTER);

        // action to switch cards
        btnHome.addActionListener(e -> cardLayout.show(rightContentPanel, "HOME"));
        btnRecommend.addActionListener(e -> cardLayout.show(rightContentPanel, "RECOMMEND"));
        btnHistory.addActionListener(e -> cardLayout.show(rightContentPanel, "HISTORY"));
        btnFeedback.addActionListener(e -> cardLayout.show(rightContentPanel, "FEEDBACK"));
        btnProfile.addActionListener(e -> cardLayout.show(rightContentPanel, "PROFILE"));
        
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(200, 45));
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