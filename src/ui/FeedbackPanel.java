package ui;

import model.Appointment;
import model.Customer;
import service.AppointmentService;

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

// Customer
// appears in Feedback page
// to view technician feedback and their comments
public class FeedbackPanel extends JPanel {

    private final Customer me;

    private JPanel topBarPanel;
    private JLabel lblTitle;
    private JTextField tfSearch;
    private JButton btnFilter;
    
    private JScrollPane tableScroll;
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    
    private JPanel buttonPanel;
    private JButton btnAddComment;
    private JButton btnRefresh;

    public FeedbackPanel(Customer me) {
        this.me = me;
        initializeUI();
        refreshTable();

        btnRefresh.addActionListener(e -> {
            refreshTable();
            tfSearch.setText("Search...");
            tfSearch.setForeground(Color.GRAY);
            rowSorter.setRowFilter(null);
        });
        btnAddComment.addActionListener(e -> doAddComment());
        btnFilter.addActionListener(e -> applyFilter());
        
        // double click to add/edit comment instantly
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent me) {
                if (me.getClickCount() == 2) {
                    doAddComment();
                }
            }
        });
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // top bar, title and search
        topBarPanel = new JPanel();
        topBarPanel.setBackground(new Color(250, 250, 250));
        topBarPanel.setLayout(new BorderLayout());

        lblTitle = new JLabel("Technical Feedback & Support");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        topBarPanel.add(lblTitle, BorderLayout.WEST);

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
        
        btnFilter = new JButton("Filter");
        styleModernButton(btnFilter, new Dimension(90, 30));
        rightTopPanel.add(btnFilter);
        
        topBarPanel.add(rightTopPanel, BorderLayout.EAST);
        add(topBarPanel, BorderLayout.NORTH);

        // table 
        String[] columns = {"Appt ID", "Car Plate", "Subject / Service", "Date / Time", "Status", "Tech Feedback"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);
        
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(242, 244, 247));
        
        tableScroll = new JScrollPane(table);
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        add(tableScroll, BorderLayout.CENTER);

        // bottom buttons
        buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(250, 250, 250));
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        
        btnAddComment = new JButton("Add / Edit My Comment");
        styleModernButton(btnAddComment, new Dimension(180, 40));
        buttonPanel.add(btnAddComment);
        
        btnRefresh = new JButton("Refresh");
        styleModernButton(btnRefresh, new Dimension(110, 40));
        buttonPanel.add(btnRefresh);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void styleModernButton(JButton button, Dimension size) {
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBackground(new Color(30, 40, 55)); 
        button.setForeground(Color.WHITE);
        button.setPreferredSize(size);
    }

    // load all appointment to the table
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Appointment a : AppointmentService.findByCustomer(me.getUserId())) {
            String formattedDate = a.getDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a"));
            tableModel.addRow(new Object[]{
                    a.getAppointmentId(), 
                    a.getCarPlate(),
                    a.getServiceType() + " Service", 
                    formattedDate, 
                    a.getStatus(),
                    a.getTechnicianFeedback()
            });
        }
    }
    
    // text filter
    private void applyFilter() {
        String text = tfSearch.getText().trim();
        if (text.isEmpty() || text.equals("Search...")) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    // let customer add or edit comment to the appointment
    private void doAddComment() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pick an appointment",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(row);
        String apptId = (String) tableModel.getValueAt(modelRow, 0);
        Appointment a = AppointmentService.findById(apptId);
        if (a == null) return;
        
        // validation, can't comment if it's SCHEDULED
        if (Appointment.STATUS_SCHEDULED.equals(a.getStatus())) {
            JOptionPane.showMessageDialog(this,
                    "You can only comment on completed/paid services",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String c = (String) JOptionPane.showInputDialog(this,
                "Comment for counter staff and technician:",
                "Comment", JOptionPane.QUESTION_MESSAGE, null, null,
                a.getCustomerComment());
                
        if (c == null) return;
        if (c.contains("|")) {
            JOptionPane.showMessageDialog(this, "'|' is not allowed",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        a.setCustomerComment(c);
        AppointmentService.update(a);
        refreshTable();
    }
}