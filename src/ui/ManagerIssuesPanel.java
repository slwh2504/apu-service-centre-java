package ui;

import model.Issue;
import service.IssueService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;


// Manager
// appears in Staff Requests page
// allow user to view and respond to technician's issues and request
public class ManagerIssuesPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter; 
    private JTextField tfSearch; 
    
    private JLabel lblIssueId, lblTech, lblSubject, lblDesc;
    private JTextArea taReply;
    private JComboBox<String> cbStatus;
    private JButton btnSave;

    public ManagerIssuesPanel() {
        initializeUI();
        refreshTable();
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(250, 250, 250));
        
        JLabel lblTitle = new JLabel("Tech Help Requests & Issues");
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
        
        JButton btnRefresh = createModernButton("Refresh", false);
        btnRefresh.setPreferredSize(new Dimension(80, 35));
        btnRefresh.addActionListener(e -> {
            refreshTable();
            tfSearch.setText("Search...");
            tfSearch.setForeground(Color.GRAY);
            rowSorter.setRowFilter(null);
        });
        rightTopPanel.add(btnRefresh);

        topBar.add(rightTopPanel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JPanel splitPanel = new JPanel(new BorderLayout(20, 0));
        splitPanel.setBackground(new Color(250, 250, 250));

        // left side, table
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(new LineBorder(new Color(230, 230, 230)));

        String[] cols = {"ID", "Technician", "Category", "Priority", "Status"};
        tableModel = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(tableModel);
        
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);
        
        table.setRowHeight(40); table.setShowGrid(false);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(Color.WHITE);
        
        table.getSelectionModel().addListSelectionListener(e -> loadIssueDetails());
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        splitPanel.add(tableContainer, BorderLayout.CENTER);

        // right side, reply form
        JPanel detailPanel = new JPanel(new BorderLayout(0, 15));
        detailPanel.setPreferredSize(new Dimension(350, 0));
        detailPanel.setBackground(Color.WHITE);
        detailPanel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(230,230,230)), new EmptyBorder(20,20,20,20)));

        JPanel formInfo = new JPanel();
        formInfo.setLayout(new BoxLayout(formInfo, BoxLayout.Y_AXIS));
        formInfo.setBackground(Color.WHITE);

        lblIssueId = new JLabel("Select an issue to review");
        lblIssueId.setFont(new Font("SansSerif", Font.BOLD, 18));
        formInfo.add(lblIssueId); formInfo.add(Box.createVerticalStrut(15));

        lblTech = new JLabel("Technician: --"); formInfo.add(lblTech);
        lblSubject = new JLabel("Subject: --"); formInfo.add(lblSubject);
        formInfo.add(Box.createVerticalStrut(15));
        
        formInfo.add(new JLabel("Description:"));
        lblDesc = new JLabel("<html><i>No description</i></html>");
        lblDesc.setForeground(Color.DARK_GRAY);
        formInfo.add(lblDesc);
        formInfo.add(Box.createVerticalStrut(20));

        formInfo.add(new JLabel("Your Reply:"));
        taReply = new JTextArea(4, 20); taReply.setLineWrap(true); taReply.setWrapStyleWord(true);
        formInfo.add(new JScrollPane(taReply));
        formInfo.add(Box.createVerticalStrut(15));

        formInfo.add(new JLabel("Update Status:"));
        cbStatus = new JComboBox<>(new String[]{"OPEN", "URGENT", "RESOLVED", "CLOSED"});
        cbStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        formInfo.add(cbStatus);

        detailPanel.add(formInfo, BorderLayout.CENTER);

        btnSave = createModernButton("Save Response", true);
        btnSave.addActionListener(e -> saveReply());
        detailPanel.add(btnSave, BorderLayout.SOUTH);

        splitPanel.add(detailPanel, BorderLayout.EAST);
        add(splitPanel, BorderLayout.CENTER);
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

    private JButton createModernButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setOpaque(true); 
        btn.setContentAreaFilled(true); 
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(150, 45));
        
        if (primary) {
            btn.setBackground(new Color(30, 40, 55)); 
            btn.setForeground(Color.WHITE);
            btn.setBorderPainted(false);
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(Color.DARK_GRAY);
            btn.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            btn.setBorderPainted(true);
        }
        return btn;
    }

    // refresh the table
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Issue i : IssueService.loadAll()) {
            tableModel.addRow(new Object[]{ i.getIssueId(), UserService.displayName(i.getTechnicianId()), i.getCategory(), i.getPriority(), i.getStatus() });
        }
    }

    // load issue detail to right panel when a row is selected
    private void loadIssueDetails() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        String id = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        Issue i = IssueService.loadAll().stream().filter(issue -> issue.getIssueId().equals(id)).findFirst().orElse(null);
        if (i != null) {
            lblIssueId.setText("Reviewing " + i.getIssueId());
            lblTech.setText("Technician: " + UserService.displayName(i.getTechnicianId()));
            lblSubject.setText("<html><b>Subject:</b> " + i.getSubject() + "</html>");
            lblDesc.setText("<html>" + i.getDescription() + "<br><br><i>Related Appt: " + i.getRelatedAppointment() + "</i></html>");
            taReply.setText(i.getManagerReply().equals("No reply yet") ? "" : i.getManagerReply());
            cbStatus.setSelectedItem(i.getStatus());
        }
    }

    private void saveReply() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        String id = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        Issue i = IssueService.loadAll().stream().filter(issue -> issue.getIssueId().equals(id)).findFirst().orElse(null);
        if (i != null) {
            i.setManagerReply(taReply.getText());
            i.setStatus((String) cbStatus.getSelectedItem());
            IssueService.update(i);
            JOptionPane.showMessageDialog(this, "Reply saved and status updated to " + i.getStatus() + ".");
            refreshTable();
        }
    }
}