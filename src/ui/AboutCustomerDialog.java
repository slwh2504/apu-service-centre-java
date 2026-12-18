package ui;

import model.Appointment;
import model.ServicePrice;
import model.User;
import service.AppointmentService;
import service.PriceService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;    

// Technician
// appear when user click "About Customer" in My Assignment Page
// shows customer's information, past service history, total spent, self and others technician's notes
public class AboutCustomerDialog extends JDialog {

    private final Appointment currentJob;
    private final Runnable onStartJob;

    public AboutCustomerDialog(Window parent, Appointment currentJob, Runnable onStartJob) {
        super(parent, "About this Customer", ModalityType.APPLICATION_MODAL);
        this.currentJob = currentJob;
        this.onStartJob = onStartJob;
        initializeUI();
    }

    private void initializeUI() {
        setSize(850, 650);
        setLocationRelativeTo(getParent());

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(new Color(248, 245, 240));
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        setContentPane(mainPanel);

        // find the actual customer info using ID
        String custId = currentJob.getCustomerId();
        User cust = UserService.findById(custId);
        
        // get all appointment by customer
        List<Appointment> customerAppts = AppointmentService.loadAll().stream()
                .filter(a -> a.getCustomerId().equals(custId))
                .collect(Collectors.toList());

        // calculate completed appointment, scheduled appointment, total appointment
        long compCount = 0;
        long schedCount = 0;
        double totalSpent = 0.0;
        ServicePrice prices = PriceService.load();
        
        // the recent completed appointment with technician feedback (Filtered for THIS car!)
        Appointment lastCompletedJob = null;

        for (Appointment a : customerAppts) {
            if (a.getStatus().equals("COMPLETED") || a.getStatus().equals("PAID")) {
                compCount++;
                totalSpent += prices.getPriceFor(a.getServiceType());
                
                // find the recent completed job with feedback
                if (a.getCarPlate().equals(currentJob.getCarPlate()) && a.getTechnicianFeedback() != null && !a.getTechnicianFeedback().isEmpty()) {
                    if (lastCompletedJob == null || a.getDateTime().isAfter(lastCompletedJob.getDateTime())) {
                        lastCompletedJob = a;
                    }
                }
            } else if (a.getStatus().equals("SCHEDULED") || a.getStatus().equals("IN_PROGRESS")) {
                schedCount++;
            }
        }

        // top sections with titles
        JPanel headPanel = new JPanel(new GridLayout(2, 1));
        headPanel.setBackground(new Color(248, 245, 240));
        JLabel lblTitle = new JLabel("About this Customer");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel lblSub = new JLabel("Read before you start — previous service history and known issues for this vehicle");
        lblSub.setForeground(Color.GRAY);
        headPanel.add(lblTitle); headPanel.add(lblSub);
        mainPanel.add(headPanel, BorderLayout.NORTH);

        // center panel
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(248, 245, 240));

        // profile card and note panel
        JPanel cardRow = new JPanel(new GridLayout(1, 2, 15, 0));
        cardRow.setBackground(new Color(248, 245, 240));
        cardRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        cardRow.setAlignmentX(Component.LEFT_ALIGNMENT); 

        String cName = cust != null ? cust.getName() : "Unknown";
        String cPhone = cust != null ? cust.getPhone() : "--";
        String initials = cName.length() >= 2 ? cName.substring(0,2).toUpperCase() : "CU";

        // left profile card
        JPanel profileCard = createCardBase();
        profileCard.setLayout(new BorderLayout(15, 10));
        
        JLabel lblAvatar = new JLabel(initials, SwingConstants.CENTER);
        lblAvatar.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblAvatar.setOpaque(true); lblAvatar.setBackground(new Color(220, 235, 255)); lblAvatar.setForeground(new Color(40, 80, 150));
        lblAvatar.setPreferredSize(new Dimension(60, 60));
        
        JPanel pInfo = new JPanel(new GridLayout(2, 1)); pInfo.setBackground(Color.WHITE);
        JLabel pName = new JLabel(cName); pName.setFont(new Font("SansSerif", Font.BOLD, 18));
        
        JLabel pMeta = new JLabel(custId + " • Servicing: " + currentJob.getCarPlate()); 
        pMeta.setForeground(Color.GRAY);
        pInfo.add(pName); pInfo.add(pMeta);
        
        JPanel topProf = new JPanel(new BorderLayout(15, 0)); topProf.setBackground(Color.WHITE);
        topProf.add(lblAvatar, BorderLayout.WEST); topProf.add(pInfo, BorderLayout.CENTER);
        profileCard.add(topProf, BorderLayout.NORTH);

        JPanel botProf = new JPanel(new GridLayout(3, 1)); botProf.setBackground(Color.WHITE);
        botProf.add(new JLabel("<html><font color='gray'>Phone:</font> " + cPhone + "</html>"));
        botProf.add(new JLabel("<html><font color='gray'>Total services:</font> <b>" + compCount + " completed • " + schedCount + " scheduled</b></html>"));
        botProf.add(new JLabel("<html><font color='gray'>Total spent:</font> <b>RM " + String.format("%.2f", totalSpent) + "</b></html>"));
        profileCard.add(botProf, BorderLayout.CENTER);
        
        // right note card
        JPanel warnCard = new JPanel(new BorderLayout(0, 10));
        warnCard.setBackground(new Color(255, 245, 220));
        warnCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(240, 200, 100)), new EmptyBorder(15, 15, 15, 15)));
        
        JLabel wTitle = new JLabel("⚠ Tech notes from last visit (" + currentJob.getCarPlate() + ")");
        wTitle.setFont(new Font("SansSerif", Font.BOLD, 14)); wTitle.setForeground(new Color(150, 80, 0));
        warnCard.add(wTitle, BorderLayout.NORTH);
        
        String notesHtml = "<i>No previous notes found for this specific vehicle.</i>";
        if (lastCompletedJob != null) {
            String techName = UserService.displayName(lastCompletedJob.getTechnicianId());
            notesHtml = "<html>" + lastCompletedJob.getAppointmentId() + " (" + lastCompletedJob.getDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy")) + ") — " + techName + ":<br><br><i>\"" + lastCompletedJob.getTechnicianFeedback() + "\"</i></html>";
        }
        
        JLabel wBody = new JLabel(notesHtml);
        wBody.setFont(new Font("SansSerif", Font.PLAIN, 13));
        wBody.setVerticalAlignment(SwingConstants.TOP);
        warnCard.add(wBody, BorderLayout.CENTER);

        cardRow.add(profileCard); cardRow.add(warnCard);
        centerPanel.add(cardRow);
        centerPanel.add(Box.createVerticalStrut(25));

        JPanel tableTitlePanel = new JPanel(new GridLayout(2, 1));
        tableTitlePanel.setBackground(new Color(248, 245, 240));
        tableTitlePanel.setAlignmentX(Component.LEFT_ALIGNMENT); 
        
        // table that show past service
        JLabel tblTitle = new JLabel("Past Services (Filtered for " + currentJob.getCarPlate() + ")");
        tblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        tableTitlePanel.add(tblTitle);
        
        JLabel tblSub = new JLabel("In reverse chronological order");
        tblSub.setForeground(Color.GRAY);
        tableTitlePanel.add(tblSub);
        
        centerPanel.add(tableTitlePanel);
        centerPanel.add(Box.createVerticalStrut(10));

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(Color.WHITE);
        tableWrapper.setBorder(new LineBorder(new Color(230, 230, 230)));
        tableWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] cols = {"DATE", "APPT", "PLATE", "SERVICE", "TECHNICIAN", "STATUS", "FEEDBACK"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        
        // sort past appointment by date AND filter by current car plate
        List<Appointment> pastAppts = customerAppts.stream()
                .filter(a -> a.getCarPlate().equals(currentJob.getCarPlate()))
                .sorted((a1, a2) -> a2.getDateTime().compareTo(a1.getDateTime()))
                .collect(Collectors.toList());
                
        for (Appointment a : pastAppts) {
            String feedback = a.getTechnicianFeedback();
            if (feedback == null || feedback.isEmpty()) feedback = "--";
            
            model.addRow(new Object[]{
                a.getDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy")), 
                a.getAppointmentId(), 
                a.getCarPlate(),
                a.getServiceType(), 
                UserService.displayName(a.getTechnicianId()), 
                a.getStatus(), 
                feedback
            });
        }
        
        JTable table = new JTable(model);
        table.setRowHeight(40); table.setShowGrid(false);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(Color.WHITE);
        
        // double click and view detail notes
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        String apptId = (String) model.getValueAt(row, 1);
                        String feedback = (String) model.getValueAt(row, 6);
                        
                        JTextArea ta = new JTextArea(feedback);
                        ta.setLineWrap(true);
                        ta.setWrapStyleWord(true);
                        ta.setEditable(false);
                        ta.setFont(new Font("SansSerif", Font.PLAIN, 14));
                        ta.setMargin(new Insets(15, 15, 15, 15));
                        
                        JScrollPane sp = new JScrollPane(ta);
                        sp.setPreferredSize(new Dimension(400, 200));
                        sp.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                        
                        JOptionPane.showMessageDialog(AboutCustomerDialog.this, sp, "Feedback for " + apptId, JOptionPane.PLAIN_MESSAGE);
                    }
                }
            }
        });
        
        tableWrapper.add(new JScrollPane(table), BorderLayout.CENTER);
        centerPanel.add(tableWrapper);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // bottom button
        JPanel botPanel = new JPanel(new BorderLayout());
        botPanel.setBackground(new Color(248, 245, 240));
        
        JLabel tip = new JLabel("Tip: Double click a table row to view full feedback if it is too long.");
        tip.setFont(new Font("SansSerif", Font.ITALIC, 12)); tip.setForeground(Color.GRAY);
        botPanel.add(tip, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(new Color(248, 245, 240));
        
        JButton btnClose = new JButton("Close");
        btnClose.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnClose.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnClose.setBackground(Color.WHITE); btnClose.setForeground(Color.DARK_GRAY);
        btnClose.setBorder(new LineBorder(Color.LIGHT_GRAY)); btnClose.setPreferredSize(new Dimension(120, 40));
        btnClose.setFocusPainted(false); btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> dispose());

        JButton btnStart = new JButton("Inspection Form →");
        btnStart.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnStart.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        
        // lock for Cancelled job
        if (currentJob.getStatus().equals("CANCELLED")) {
            btnStart.setEnabled(false);
            btnStart.setText("Job Cancelled 🔒");
            btnStart.setBackground(new Color(220, 220, 220)); 
            btnStart.setForeground(Color.DARK_GRAY);
            btnStart.setBorder(new LineBorder(Color.GRAY));
        } else {
            btnStart.setEnabled(true);
            btnStart.setText("Inspection Form →");
            btnStart.setBackground(new Color(30, 40, 55)); 
            btnStart.setForeground(Color.WHITE);
            btnStart.setBorderPainted(false); 
        }
        
        btnStart.setPreferredSize(new Dimension(150, 40));
        btnStart.setFocusPainted(false); btnStart.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btnStart.addActionListener(e -> {
            dispose();
            if (onStartJob != null) onStartJob.run();
        });

        actions.add(btnClose); actions.add(btnStart);
        botPanel.add(actions, BorderLayout.EAST);
        
        mainPanel.add(botPanel, BorderLayout.SOUTH);
    }

    private JPanel createCardBase() {
        JPanel p = new JPanel(); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(230, 230, 230)), new EmptyBorder(15, 15, 15, 15)));
        return p;
    }
}