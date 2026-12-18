package ui;

import model.Appointment;
import model.Payment;
import model.User;
import service.AppointmentService;
import service.PaymentService;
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
// appear in System Report page
// allow manager to view financial and system report
public class SystemReportsPanel extends JPanel {
    private final User me;
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField tfSearch;

    public SystemReportsPanel(User me) {
        this.me = me;
        initializeUI();
        refreshData();
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel topSection = new JPanel(new BorderLayout(0, 20));
        topSection.setBackground(new Color(250, 250, 250));

        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(new Color(250, 250, 250));
        
        JLabel lblTitle = new JLabel("Financial & System Reports");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        headerBar.add(lblTitle, BorderLayout.WEST);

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
        
        headerBar.add(rightTopPanel, BorderLayout.EAST);
        topSection.add(headerBar, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setBackground(new Color(250, 250, 250));
        topSection.add(statsPanel, BorderLayout.CENTER);
        add(topSection, BorderLayout.NORTH);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        String[] cols = {"Appt ID", "Date", "Customer", "Car Plate", "Service Type", "Amount Paid"};
        tableModel = new DefaultTableModel(cols, 0) {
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
        
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent me) {
                if (me.getClickCount() == 2) showReceipt();
            }
        });
        
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setBackground(new Color(250, 250, 250));
        
        JButton btnRefresh = createModernButton("Refresh", false);
        btnRefresh.setPreferredSize(new Dimension(100, 40));
        btnRefresh.addActionListener(e -> {
            refreshData();
            tfSearch.setText("Search...");
            tfSearch.setForeground(Color.GRAY);
            rowSorter.setRowFilter(null);
        });
        
        JButton btnReceipt = createModernButton("View Official Receipt", true);
        btnReceipt.setPreferredSize(new Dimension(180, 40));
        btnReceipt.addActionListener(e -> showReceipt());
        
        bottomBar.add(btnRefresh);
        bottomBar.add(btnReceipt);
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

    // refresh stat and table
    private void refreshData() {
        tableModel.setRowCount(0);
        double totalRev = 0;
        int completedCount = 0;

        for (Appointment a : AppointmentService.loadAll()) {
            if (a.isCompletedOrPaid()) {
                completedCount++;
                Payment pay = PaymentService.findByAppointment(a.getAppointmentId());
                if (pay != null) {
                    totalRev += pay.getAmount();
                    tableModel.addRow(new Object[]{
                        a.getAppointmentId(),
                        a.getDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                        UserService.displayName(a.getCustomerId()),
                        a.getCarPlate(), 
                        a.getServiceType() + " Service",
                        String.format("RM %.2f", pay.getAmount())
                    });
                }
            }
        }

        JPanel topSection = (JPanel) getComponent(0);
        JPanel statsPanel = (JPanel) topSection.getComponent(1);
        statsPanel.removeAll();
        statsPanel.add(createMiniStat("Total Collected Revenue", String.format("RM %.2f", totalRev), new Color(40, 150, 80)));
        statsPanel.add(createMiniStat("Completed Services", String.valueOf(completedCount), new Color(40, 80, 150)));
        statsPanel.add(createMiniStat("Average Ticket Size", completedCount == 0 ? "RM 0.00" : String.format("RM %.2f", totalRev / completedCount), new Color(220, 120, 0)));
        statsPanel.revalidate();
        statsPanel.repaint();
    }

    // show receipt
    private void showReceipt() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a payment row first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String apptId = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        Appointment a = AppointmentService.findById(apptId);
        Payment pay = PaymentService.findByAppointment(apptId);
        if (a == null || pay == null) return;
        
        String receipt = pay.generateReceipt(
                UserService.displayName(a.getCustomerId()),
                UserService.displayName(a.getTechnicianId()),
                UserService.displayName(a.getCounterStaffId()),
                a.getServiceType(), a.getCarPlate());

        JTextArea ta = new JTextArea(receipt);
        ta.setEditable(false);
        ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        ta.setBackground(new Color(248, 249, 250));
        ta.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(440, 400));
        sp.setBorder(BorderFactory.createLineBorder(new Color(215, 215, 215)));
        
        JOptionPane.showMessageDialog(this, sp, "Official Receipt", JOptionPane.PLAIN_MESSAGE);
    }

    private JPanel createMiniStat(String title, String value, Color edgeColor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, edgeColor),
            BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)), new EmptyBorder(15, 15, 15, 15))
        ));
        JLabel lblT = new JLabel(title); lblT.setForeground(Color.GRAY);
        JLabel lblV = new JLabel(value); lblV.setFont(new Font("SansSerif", Font.BOLD, 22));
        p.add(lblT, BorderLayout.NORTH); p.add(lblV, BorderLayout.CENTER);
        return p;
    }
    
    private JButton createModernButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setBorderPainted(false); btn.setFocusPainted(false);
        if(primary) { 
            btn.setBackground(new Color(30, 40, 55)); btn.setForeground(Color.WHITE); 
        } else { 
            btn.setBackground(Color.WHITE); btn.setForeground(Color.DARK_GRAY); btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); btn.setBorderPainted(true); 
        }
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); return btn;
    }
}