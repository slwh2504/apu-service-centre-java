package ui;

import model.Appointment;
import model.User;
import service.AppointmentService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;


// Manager
// appear in View Feedback page
// allow manager to view all customer comment and technician feedback and view appointment details
public class ViewFeedbackPanel extends JPanel {
    private final User me;
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter; 
    private JTextField tfSearch; 

    public ViewFeedbackPanel(User me) {
        this.me = me;
        initializeUI();
        refreshTable();
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(250, 250, 250));
        JLabel lblTitle = new JLabel("Customer Feedback & Reviews");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        topBar.add(lblTitle, BorderLayout.WEST);

        JPanel rightTopPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightTopPanel.setBackground(new Color(250, 250, 250));

        tfSearch = new JTextField(15);
        tfSearch.setText("Search...");
        tfSearch.setForeground(Color.GRAY);
        tfSearch.setFont(new Font("SansSerif", Font.PLAIN, 13));

        tfSearch.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (tfSearch.getText().equals("Search...")) {
                    tfSearch.setText("");
                    tfSearch.setForeground(Color.BLACK);
                }
            }
            public void focusLost(FocusEvent evt) {
                if (tfSearch.getText().isEmpty()) {
                    tfSearch.setForeground(Color.GRAY);
                    tfSearch.setText("Search...");
                }
            }
        });
        rightTopPanel.add(tfSearch);

        JButton btnFilter = createModernButton("Filter", false);
        btnFilter.setPreferredSize(new Dimension(80, 35));
        btnFilter.addActionListener(e -> applyFilter());
        rightTopPanel.add(btnFilter);
        
        topBar.add(rightTopPanel, BorderLayout.EAST);
        
        add(topBar, BorderLayout.NORTH);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        String[] cols = {"Appt ID", "Car Plate", "Customer", "Service Type", "Date", "Tech Feedback", "Customer Comment"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);
        
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setRowHeight(45); 
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(242, 244, 247));

        // double click to view details
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent me) {
                if (me.getClickCount() == 2) openDetailsPage();
            }
        });

        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomBar.setBackground(new Color(250, 250, 250));
        
        JButton btnView = createModernButton("View Full Details", true);
        btnView.addActionListener(e -> openDetailsPage());
        
        JButton btnRefresh = createModernButton("Refresh Data", false);
        btnRefresh.addActionListener(e -> {
            refreshTable();
            tfSearch.setText("Search...");
            tfSearch.setForeground(Color.GRAY);
            rowSorter.setRowFilter(null);
        });
        
        bottomBar.add(btnView);
        bottomBar.add(btnRefresh);
        add(bottomBar, BorderLayout.SOUTH);
    }
    
    // filter
    private void applyFilter() {
        String text = tfSearch.getText().trim();
        if (text.isEmpty() || text.equals("Search...")) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    // open a dialog to show appointment detail and feedback and comment
    private void openDetailsPage() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String apptId = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        Appointment a = AppointmentService.findById(apptId);
        if (a == null) return;

        JDialog detailsDialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Feedback Details", Dialog.ModalityType.APPLICATION_MODAL);
        detailsDialog.setSize(550, 450);
        detailsDialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);

        String info = "<html><h2 style='margin-top:0;'>Case ID: " + a.getAppointmentId() + "</h2>"
                + "<b>Customer:</b> " + UserService.displayName(a.getCustomerId()) + "<br>"
                + "<b>Vehicle Plate:</b> " + a.getCarPlate() + "<br>" 
                + "<b>Service:</b> " + a.getServiceType() + " | <b>Date:</b> " + a.getDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                + "<br></html>";
        panel.add(new JLabel(info), BorderLayout.NORTH);

        JTextArea taDetails = new JTextArea();
        taDetails.setEditable(false);
        taDetails.setLineWrap(true);
        taDetails.setWrapStyleWord(true);
        taDetails.setFont(new Font("SansSerif", Font.PLAIN, 14));
        taDetails.setText("--- TECHNICIAN FEEDBACK ---\n" + (a.getTechnicianFeedback().isEmpty() ? "No feedback yet." : a.getTechnicianFeedback())
                + "\n\n--- CUSTOMER COMMENT ---\n" + (a.getCustomerComment().isEmpty() ? "No comment yet." : a.getCustomerComment()));
        taDetails.setBackground(new Color(248, 248, 248));
        taDetails.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        panel.add(new JScrollPane(taDetails), BorderLayout.CENTER);

        JButton btnOk = createModernButton("Close", false);
        btnOk.addActionListener(e -> detailsDialog.dispose());
        JPanel bp = new JPanel(); bp.setBackground(Color.WHITE); bp.add(btnOk);
        panel.add(bp, BorderLayout.SOUTH);

        detailsDialog.setContentPane(panel);
        detailsDialog.setVisible(true);
    }

    // refresh table 
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Appointment a : AppointmentService.loadAll()) { 
            if (!a.getCustomerComment().isEmpty() || !a.getTechnicianFeedback().isEmpty()) {
                tableModel.addRow(new Object[]{
                        a.getAppointmentId(), 
                        a.getCarPlate(), 
                        UserService.displayName(a.getCustomerId()), 
                        a.getServiceType() + " Service",
                        a.getDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                        a.getTechnicianFeedback().isEmpty() ? "—" : a.getTechnicianFeedback(),
                        a.getCustomerComment().isEmpty() ? "—" : a.getCustomerComment()
                });
            }
        }
    }

    private JButton createModernButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(160, 40));
        if(primary) {
            btn.setBackground(new Color(30, 40, 55)); btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(Color.WHITE); btn.setForeground(Color.DARK_GRAY); btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); btn.setBorderPainted(true);
        }
        return btn;
    }
}