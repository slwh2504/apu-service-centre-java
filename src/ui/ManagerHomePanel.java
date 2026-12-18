package ui;

import model.Appointment;
import model.Payment;
import model.ServicePrice;
import model.User;
import service.AppointmentService;
import service.PaymentService;
import service.PriceService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

// Manager
// appear after logged in as manager
// show stat cards, table of recent bookings and quick action 
public class ManagerHomePanel extends JPanel {
    private final User me;
    private final Consumer<String> nav;

    private JLabel lblWelcome;

    public ManagerHomePanel(User me, Consumer<String> nav) {
        this.me = me;
        this.nav = nav;
        initializeUI();
    }

    public void refreshProfileData() {
        removeAll();
        initializeUI();
        revalidate();
        repaint();
    }

    private void initializeUI() {
        setBackground(new Color(248, 245, 240));
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(30, 30, 30, 30));

        // header and welcome message
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 245, 240));
        
        lblWelcome = new JLabel("Welcome back, " + me.getName());
        lblWelcome.setFont(new Font("SansSerif", Font.BOLD, 28));
        headerPanel.add(lblWelcome, BorderLayout.NORTH);

        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));
        JLabel lblDateRole = new JLabel("System Role: " + me.getRole() + " • " + dateStr);
        lblDateRole.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblDateRole.setForeground(Color.GRAY);
        headerPanel.add(lblDateRole, BorderLayout.SOUTH);
        
        add(headerPanel, BorderLayout.NORTH);

        
        // calculate total revenue from txt file
        double totalRevenue = 0.0;
        List<Payment> allPayments = PaymentService.loadAll();
        for (Payment p : allPayments) {
            totalRevenue += p.getAmount();
        }

        // calculate appointments from txt file
        List<Appointment> allAppts = AppointmentService.loadAll();
        long schedCount = allAppts.stream().filter(a -> a.getStatus().equals("SCHEDULED")).count();
        long compCount = allAppts.stream().filter(a -> a.getStatus().equals("COMPLETED") || a.getStatus().equals("PAID")).count();

        // calculate staff from txt file
        List<User> techs = UserService.findByRole("TECHNICIAN");
        List<User> counters = UserService.findByRole("COUNTER_STAFF");
        int totalStaff = techs.size() + counters.size();

        // calculate customers from txt file
        int totalCust = UserService.findByRole("CUSTOMER").size();

        // stat cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setBackground(new Color(248, 245, 240));

        statsPanel.add(createStatCard("Total Revenue (All Time)", String.format("RM %.2f", totalRevenue), allPayments.size() + " payments collected", new Color(40, 80, 150)));
        statsPanel.add(createStatCard("Total Appointments", String.valueOf(allAppts.size()), schedCount + " scheduled • " + compCount + " completed", new Color(40, 150, 80)));
        statsPanel.add(createStatCard("Active Staff", String.valueOf(totalStaff), techs.size() + " technicians • " + counters.size() + " counter", new Color(200, 120, 40)));
        statsPanel.add(createStatCard("Total Customers", String.valueOf(totalCust), "Registered in system", new Color(150, 80, 200)));

        JPanel centerPanel = new JPanel(new BorderLayout(20, 20));
        centerPanel.setBackground(new Color(248, 245, 240));
        centerPanel.add(statsPanel, BorderLayout.NORTH);

        JPanel bottomSplit = new JPanel(new BorderLayout(20, 0));
        bottomSplit.setBackground(new Color(248, 245, 240));

        // left, recent booking table
        JPanel recentPanel = createCardBase();
        recentPanel.setLayout(new BorderLayout(0, 15));
        
        JPanel rHead = new JPanel(new GridLayout(2,1)); 
        rHead.setBackground(Color.WHITE);
        JLabel rTitle = new JLabel("Recent Bookings"); 
        rTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel rSub = new JLabel("Latest activity across all counter staff"); 
        rSub.setForeground(Color.GRAY);
        rHead.add(rTitle); rHead.add(rSub);
        recentPanel.add(rHead, BorderLayout.NORTH);

        String[] cols = {"APPT", "CUSTOMER", "SERVICE", "STATUS", "AMOUNT"};
        DefaultTableModel tableModel = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; }};
        JTable table = new JTable(tableModel);
        table.setRowHeight(40); table.setShowGrid(false);
        table.getTableHeader().setBackground(Color.WHITE); 
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        
        List<Appointment> recentAppts = allAppts.stream()
                .sorted((a1, a2) -> a2.getAppointmentId().compareTo(a1.getAppointmentId()))
                .limit(5)
                .collect(Collectors.toList());
                
        ServicePrice prices = PriceService.load();
        
        for (Appointment a : recentAppts) {
            String amtStr = "--";
            if (a.getStatus().equals("PAID") || a.getStatus().equals("COMPLETED")) {
                amtStr = String.format("RM %.2f", prices.getPriceFor(a.getServiceType()));
            }
            tableModel.addRow(new Object[]{ 
                a.getAppointmentId(), 
                UserService.displayName(a.getCustomerId()), 
                a.getServiceType(), 
                a.getStatus(), 
                amtStr 
            });
        }
        
        recentPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        JLabel rFoot = new JLabel("Showing " + recentAppts.size() + " most recent — view all in System Reports", SwingConstants.CENTER);
        rFoot.setFont(new Font("SansSerif", Font.ITALIC, 12)); 
        rFoot.setForeground(Color.GRAY);
        recentPanel.add(rFoot, BorderLayout.SOUTH);

        bottomSplit.add(recentPanel, BorderLayout.CENTER);

        // right, quick actions
        JPanel actionPanel = new JPanel();
        actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
        actionPanel.setBackground(new Color(248, 245, 240));
        actionPanel.setPreferredSize(new Dimension(350, 0));

        JLabel aTitle = new JLabel("Quick Actions"); 
        aTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel aSub = new JLabel("Jump straight to common tasks"); 
        aSub.setForeground(Color.GRAY);
        
        JPanel aHead = new JPanel(new GridLayout(2,1)); 
        aHead.setBackground(new Color(248, 245, 240));
        aHead.add(aTitle); aHead.add(aSub); 
        aHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        actionPanel.add(aHead);
        actionPanel.add(Box.createVerticalStrut(15));

        actionPanel.add(createActionBtn("Add New Staff", "Manager / Counter / Technician", true, () -> nav.accept("USERS")));
        actionPanel.add(Box.createVerticalStrut(10));
        actionPanel.add(createActionBtn("View System Reports", "Revenue, counts, breakdowns", false, () -> nav.accept("REPORTS")));
        actionPanel.add(Box.createVerticalStrut(10));
        actionPanel.add(createActionBtn("Update Service Prices", "Adjust Normal / Major fees", false, () -> nav.accept("PRICES")));
        actionPanel.add(Box.createVerticalStrut(10));
        actionPanel.add(createActionBtn("Performance Monitor", "Per-technician stats & revenue", false, () -> nav.accept("PERFORMANCE")));

        bottomSplit.add(actionPanel, BorderLayout.EAST);
        centerPanel.add(bottomSplit, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createCardBase() {
        JPanel p = new JPanel(); 
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(230, 230, 230)), new EmptyBorder(20, 20, 20, 20)));
        return p;
    }

    // stat cards color border
    private JPanel createStatCard(String title, String val, String sub, Color accent) {
        JPanel p = createCardBase();
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, accent), BorderFactory.createCompoundBorder(new LineBorder(new Color(230, 230, 230)), new EmptyBorder(15, 15, 15, 15))));
        p.add(new JLabel(title), BorderLayout.NORTH);
        
        JLabel v = new JLabel(val); 
        // FIXED: Reduced font size from 30 to 24 to prevent Swing from cutting off "RM 410.00"
        v.setFont(new Font("SansSerif", Font.BOLD, 24)); 
        p.add(v, BorderLayout.CENTER);
        
        JLabel s = new JLabel(sub); 
        s.setFont(new Font("SansSerif", Font.PLAIN, 11)); 
        s.setForeground(Color.GRAY); 
        p.add(s, BorderLayout.SOUTH);
        
        return p;
    }

    // quick action button design
    private JButton createActionBtn(String title, String sub, boolean primary, Runnable action) {
        JButton btn = new JButton("<html><center><b>" + title + "</b><br><font size='3' color='" + (primary ? "#E0E0E0" : "gray") + "'>" + sub + "</font></center></html>");
        
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        btn.setPreferredSize(new Dimension(350, 80));
        btn.setFocusPainted(false); 
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        
        if (primary) { 
            btn.setBackground(new Color(30, 40, 55));
            btn.setForeground(Color.WHITE);
            btn.setBorder(new LineBorder(new Color(30, 40, 55), 1));
        } else { 
            btn.setBackground(Color.WHITE); 
            btn.setForeground(Color.DARK_GRAY); 
            btn.setBorder(new LineBorder(new Color(200, 200, 200), 1));
        }
        
        btn.addActionListener(e -> action.run());
        return btn;
    }
}