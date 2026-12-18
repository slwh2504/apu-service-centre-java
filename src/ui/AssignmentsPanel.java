package ui;

import model.Appointment;
import model.Technician;
import service.AppointmentService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;


// Technician
// appears in My Assignment Page
// to view appointment list and check customer information and open inpection form
public class AssignmentsPanel extends JPanel {

    private final Technician me;
    private final Consumer<Appointment> onInspectJob;
    private JTable table;
    private DefaultTableModel tableModel;
    
    private JLabel qlApptTitle, qlCust, qlCarPlate, qlDate, qlService, qlStatus; 
    private JTextArea qlFeedback, qlComment;
    private JButton btnStartJob, btnAbout;
    
    private JButton btnCurr, btnSch, btnComp;
    private String activeFilter = "ALL"; 

    public AssignmentsPanel(Technician me, Consumer<Appointment> onInspectJob) {
        this.me = me;
        this.onInspectJob = onInspectJob;
        initializeUI();
        refreshTable();
        
        // refresh table and show date when panel pop out
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                refreshTable();
            }
        });
    }

    private void initializeUI() {
        setBackground(new Color(248, 245, 240));
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // top section, title and filter button
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(248, 245, 240));
        
        JPanel titleArea = new JPanel(new GridLayout(2,1));
        titleArea.setBackground(new Color(248, 245, 240));
        JLabel lblTitle = new JLabel("My Assigned Work Orders");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 26));
        JLabel lblSub = new JLabel("All jobs ever assigned to you — click a tab to filter, click again to clear");
        lblSub.setForeground(Color.GRAY);
        titleArea.add(lblTitle); titleArea.add(lblSub);
        topPanel.add(titleArea, BorderLayout.WEST);

        // filter
        JPanel tabsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tabsPanel.setBackground(new Color(248, 245, 240));
        
        btnCurr = createTabButton("Current (0)");
        btnSch = createTabButton("Scheduled (0)");
        btnComp = createTabButton("Completed (0)"); 
        
        btnCurr.addActionListener(e -> setFilter("CURRENT"));
        btnSch.addActionListener(e -> setFilter("SCHEDULED"));
        btnComp.addActionListener(e -> setFilter("COMPLETED"));
        
        tabsPanel.add(btnCurr); 
        tabsPanel.add(btnSch); 
        tabsPanel.add(btnComp);
        topPanel.add(tabsPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // table and quick look panel
        JPanel splitPanel = new JPanel(new BorderLayout(20, 0));
        splitPanel.setBackground(new Color(248, 245, 240));

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(new LineBorder(new Color(230, 230, 230)));

        String[] columns = {"APPT", "DATE", "CAR PLATE", "CUSTOMER", "SERVICE", "STATUS"};
        tableModel = new DefaultTableModel(columns, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(tableModel);
        table.setShowGrid(false); table.setRowHeight(45);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setBackground(Color.WHITE);
        
        // update quick look panel when a row is selected
        table.getSelectionModel().addListSelectionListener(e -> updateQuickLook());

        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        splitPanel.add(tableContainer, BorderLayout.CENTER);

        JPanel quickLookPanel = new JPanel(new BorderLayout());
        quickLookPanel.setPreferredSize(new Dimension(350, 0));
        quickLookPanel.setBackground(Color.WHITE);
        quickLookPanel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(230,230,230)), new EmptyBorder(20,20,20,20)));
        
        JPanel qlContent = new JPanel();
        qlContent.setLayout(new BoxLayout(qlContent, BoxLayout.Y_AXIS));
        qlContent.setBackground(Color.WHITE);

        qlApptTitle = new JLabel("Select a job to preview");
        qlApptTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        qlContent.add(qlApptTitle);
        qlContent.add(Box.createVerticalStrut(20));

        qlCust = new JLabel("Customer: --"); qlContent.add(qlCust);
        qlCarPlate = new JLabel("Vehicle Plate: --"); qlContent.add(qlCarPlate); 
        qlDate = new JLabel("Date: --"); qlContent.add(qlDate);
        qlService = new JLabel("Service: --"); qlContent.add(qlService);
        qlStatus = new JLabel("Status: --"); qlContent.add(qlStatus);
        
        qlContent.add(Box.createVerticalStrut(20));
        qlContent.add(new JLabel("My Feedback:"));
        qlFeedback = new JTextArea(3, 20); qlFeedback.setLineWrap(true); qlFeedback.setWrapStyleWord(true); qlFeedback.setEditable(false);
        qlContent.add(new JScrollPane(qlFeedback));
        
        qlContent.add(Box.createVerticalStrut(10));
        qlContent.add(new JLabel("Customer Comment:"));
        qlComment = new JTextArea(2, 20); qlComment.setLineWrap(true); qlComment.setWrapStyleWord(true); qlComment.setEditable(false);
        qlContent.add(new JScrollPane(qlComment));

        quickLookPanel.add(qlContent, BorderLayout.CENTER);

        JPanel qlActions = new JPanel(new GridLayout(1, 2, 10, 0));
        qlActions.setBackground(Color.WHITE);
        
        btnAbout = createModernButton("About Customer", false);
        btnAbout.setEnabled(false); 
        btnAbout.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String apptId = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
                Appointment a = AppointmentService.findById(apptId);
                new AboutCustomerDialog(SwingUtilities.getWindowAncestor(this), a, this::jumpToInspection).setVisible(true);
            }
        });
        
        btnStartJob = createModernButton("Inspection Form →", true);
        btnStartJob.setEnabled(false); 
        btnStartJob.addActionListener(e -> jumpToInspection());
        
        qlActions.add(btnAbout); 
        qlActions.add(btnStartJob);
        quickLookPanel.add(qlActions, BorderLayout.SOUTH);

        splitPanel.add(quickLookPanel, BorderLayout.EAST);
        add(splitPanel, BorderLayout.CENTER);
    }

    // set the filter to ALL if all button are off
    private void setFilter(String filter) {
        if (activeFilter.equals(filter)) {
            activeFilter = "ALL";
        } else {
            activeFilter = filter;
        }
        updateTabVisuals();
        refreshTable();
    }

    // change button design when it's active or inactive
    private void updateTabVisuals() {
        setButtonActive(btnCurr, activeFilter.equals("CURRENT"));
        setButtonActive(btnSch, activeFilter.equals("SCHEDULED"));
        setButtonActive(btnComp, activeFilter.equals("COMPLETED"));
    }

    private void setButtonActive(JButton btn, boolean active) {
        if (active) {
            btn.setBackground(new Color(30, 40, 55));
            btn.setForeground(Color.WHITE);
            btn.setBorder(new LineBorder(new Color(30, 40, 55)));
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(Color.DARK_GRAY);
            btn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        }
    }

    private JButton createTabButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI()); // Bypasses Windows Theme
        btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 35));
        
        btn.setBackground(Color.WHITE);
        btn.setForeground(Color.DARK_GRAY);
        btn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        return btn;
    }

    private JButton createModernButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(150, 40));
        
        if(primary) { 
            btn.setBackground(new Color(30, 40, 55)); 
            btn.setForeground(Color.WHITE); 
            btn.setBorder(new LineBorder(new Color(30, 40, 55)));
        } else { 
            btn.setBackground(Color.WHITE); 
            btn.setForeground(Color.DARK_GRAY); 
            btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); 
        }
        return btn;
    }

    // load all appointment for technician, apply filter and refresh table
    private void refreshTable() {
        int selectedRow = table.getSelectedRow();
        String selectedApptId = null;
        if (selectedRow >= 0) {
            selectedApptId = (String) tableModel.getValueAt(table.convertRowIndexToModel(selectedRow), 0);
        }

        tableModel.setRowCount(0);
        int newRowToSelect = -1;
        List<Appointment> appts = AppointmentService.findByTechnician(me.getUserId());
        
        int currCount = 0, schCount = 0, compCount = 0;
        for (Appointment a : appts) {
            String s = a.getStatus();
            if (s.equals("IN_PROGRESS")) currCount++;
            else if (s.equals("SCHEDULED")) schCount++;
            else if (s.equals("COMPLETED") || s.equals("PAID")) compCount++;
        }
        btnCurr.setText("Current (" + currCount + ")");
        btnSch.setText("Scheduled (" + schCount + ")");
        btnComp.setText("Completed (" + compCount + ")");

        int rowCounter = 0;
        for (Appointment a : appts) {
            String status = a.getStatus();
            
            // filter
            if (activeFilter.equals("CURRENT") && !status.equals("IN_PROGRESS")) continue;
            if (activeFilter.equals("SCHEDULED") && !status.equals("SCHEDULED")) continue;
            if (activeFilter.equals("COMPLETED") && !(status.equals("COMPLETED") || status.equals("PAID"))) continue;

            tableModel.addRow(new Object[]{
                a.getAppointmentId(), 
                a.getDateTime().format(Appointment.DT_FORMAT),
                a.getCarPlate(), 
                UserService.displayName(a.getCustomerId()),
                a.getServiceType(), 
                a.getStatus()
            });
            
            if (a.getAppointmentId().equals(selectedApptId)) {
                newRowToSelect = rowCounter;
            }
            rowCounter++;
        }

        if (newRowToSelect >= 0) {
            int viewRow = table.convertRowIndexToView(newRowToSelect);
            table.setRowSelectionInterval(viewRow, viewRow);
        } else {
            updateQuickLook();
        }
        
        updateTabVisuals(); 
    }

    // update quick look panel
    private void updateQuickLook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            btnStartJob.setEnabled(false);
            btnStartJob.setText("Inspection Form →"); // Reset text
            btnStartJob.setBackground(new Color(30, 40, 55)); // Reset Color
            btnStartJob.setForeground(Color.WHITE);
            btnAbout.setEnabled(false);
            qlApptTitle.setText("Select a job to preview");
            qlCust.setText("Customer: --");
            qlCarPlate.setText("Vehicle Plate: --"); 
            qlDate.setText("Date: --");
            qlService.setText("Service: --");
            qlStatus.setText("Status: --");
            qlFeedback.setText("");
            qlComment.setText("");
            return;
        }
        
        String apptId = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        Appointment a = AppointmentService.findById(apptId);
        if (a != null) {
            qlApptTitle.setText(a.getAppointmentId() + " — Quick Look");
            qlCust.setText("Customer: " + UserService.displayName(a.getCustomerId()));
            qlCarPlate.setText("Vehicle Plate: " + a.getCarPlate()); 
            qlDate.setText("Date: " + a.getDateTime().format(Appointment.DT_FORMAT));
            qlService.setText("Service: " + a.getServiceType());
            qlStatus.setText("Status: " + a.getStatus());
            qlFeedback.setText(a.getTechnicianFeedback());
            qlComment.setText(a.getCustomerComment());
            
            btnAbout.setEnabled(true); 

            // look for CANCELLED assignment
            if (a.getStatus().equals("CANCELLED")) {
                btnStartJob.setEnabled(false);
                btnStartJob.setText("Job Cancelled 🔒");
                btnStartJob.setBackground(new Color(220, 220, 220)); 
                btnStartJob.setForeground(Color.DARK_GRAY);
                btnStartJob.setBorder(new LineBorder(Color.GRAY));
            } else {
                btnStartJob.setEnabled(true);
                btnStartJob.setText("Inspection Form →");
                btnStartJob.setBackground(new Color(30, 40, 55)); 
                btnStartJob.setForeground(Color.WHITE);
                btnStartJob.setBorder(new LineBorder(new Color(30, 40, 55)));
            }
        }
    }

    // call the callback to open inspection panel for appointment
    private void jumpToInspection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            String apptId = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
            onInspectJob.accept(AppointmentService.findById(apptId)); 
        }
    }
}