package ui;

import model.*;
import service.AppointmentService;
import service.PaymentService;
import service.PriceService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDateTime;


// Staff
// appear in Collect Payment page
// allow staff to collect payment and generate receipt
public class PaymentsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter; 
    private JTextField tfSearch; 

    public PaymentsPanel() {
        initializeUI();
        refreshTable();
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(250, 250, 250));
        JLabel lblTitle = new JLabel("Pending Payments");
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

        String[] columns = {"Appt ID", "Customer", "Car Plate", "Service", "Status", "Amount Due (RM)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);
        
        table.setShowGrid(false);
        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(242, 244, 247));
        
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomBar.setBackground(new Color(250, 250, 250));
        
        JButton btnRefresh = createModernButton("Refresh", false);
        btnRefresh.addActionListener(e -> {
            refreshTable();
            tfSearch.setText("Search...");
            tfSearch.setForeground(Color.GRAY);
            rowSorter.setRowFilter(null);
        });
        
        JButton btnCollect = createModernButton("Collect Payment & Print", true);
        btnCollect.addActionListener(e -> doCollect());
        
        bottomBar.add(btnRefresh);
        bottomBar.add(btnCollect);
        add(bottomBar, BorderLayout.SOUTH);
    }
    
    private void applyFilter() {
        String text = tfSearch.getText().trim();
        if (text.isEmpty() || text.equals("Search...")) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    // load all completed appointment to table
    private void refreshTable() {
        tableModel.setRowCount(0);
        ServicePrice sp = PriceService.load();
        for (Appointment a : AppointmentService.loadAll()) {
            if (!Appointment.STATUS_COMPLETED.equals(a.getStatus())) continue;
            double amt = sp.getPriceFor(a.getServiceType());
            tableModel.addRow(new Object[]{
                    a.getAppointmentId(), 
                    UserService.displayName(a.getCustomerId()), 
                    a.getCarPlate(), 
                    a.getServiceType(),
                    a.getStatus(), 
                    String.format("%.2f", amt)
            });
        }
    }

    // collect payment
    private void doCollect() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a completed appointment.", "Error", JOptionPane.ERROR_MESSAGE); return; }

        int modelRow = table.convertRowIndexToModel(row);
        String apptId = (String) tableModel.getValueAt(modelRow, 0);
        Appointment a = AppointmentService.findById(apptId);
        if (a == null) return;

        String[] methods = {"CASH", "CARD", "EWALLET"};
        String method = (String) JOptionPane.showInputDialog(this, "Payment method:", "Payment", JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
        if (method == null) return;

        double amount = PriceService.load().getPriceFor(a.getServiceType());
        Payment payment = new Payment(PaymentService.generateNewId(), apptId, amount, LocalDateTime.now(), method);
        PaymentService.add(payment);
        a.markPaid();
        AppointmentService.update(a);

        String receipt = payment.generateReceipt(UserService.displayName(a.getCustomerId()), UserService.displayName(a.getTechnicianId()), UserService.displayName(a.getCounterStaffId()), a.getServiceType(), a.getCarPlate());

        JTextArea ta = new JTextArea(receipt);
        ta.setEditable(false); ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane sp = new JScrollPane(ta); sp.setPreferredSize(new Dimension(420, 380));
        JOptionPane.showMessageDialog(this, sp, "Receipt", JOptionPane.INFORMATION_MESSAGE);

        refreshTable();
    }

    private JButton createModernButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(220, 40));
        if(primary) { btn.setBackground(new Color(30, 40, 55)); btn.setForeground(Color.WHITE); } 
        else { btn.setBackground(Color.WHITE); btn.setForeground(Color.DARK_GRAY); btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); btn.setBorderPainted(true); }
        return btn;
    }
}