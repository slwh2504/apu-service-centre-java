package ui;

import model.Appointment;
import model.Issue;
import model.Technician;
import service.AppointmentService;
import service.IssueService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;


// Technician
// appear in Issue/Help page
// allow user to submit help request or issue to manager
public class IssueHelpPanel extends JPanel {

    private final Technician me;
    private JTextField tfSubject;
    private JComboBox<String> cbCategory, cbPriority;
    private JComboBox<String> cbAppointment;
    private JTextArea taDescription;
    private JPanel historyList; 

    public IssueHelpPanel(Technician me) {
        this.me = me;
        initializeUI();
        refreshHistory();
    }

    private void initializeUI() {
        setBackground(new Color(248, 245, 240));
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // top title
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setBackground(new Color(248, 245, 240));
        JLabel lblTitle = new JLabel("Issue / Help Request");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 26));
        JLabel lblSub = new JLabel("Flag something to the manager — missing parts, customer dispute, equipment problem");
        lblSub.setForeground(Color.GRAY);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        topPanel.add(lblTitle); topPanel.add(lblSub);
        add(topPanel, BorderLayout.NORTH);

        // center split
        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        splitPanel.setBackground(new Color(248, 245, 240));

        // left, form card
        JPanel formCard = createCardBase();
        formCard.setLayout(new BorderLayout());
        
        JLabel formTitle = new JLabel("New Request");
        formTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        formTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel formContent = new JPanel();
        formContent.setLayout(new BoxLayout(formContent, BoxLayout.Y_AXIS));
        formContent.setBackground(Color.WHITE);

        formContent.add(createLabel("Subject"));
        tfSubject = new JTextField();
        tfSubject.setPreferredSize(new Dimension(100, 40));
        tfSubject.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        formContent.add(tfSubject);
        formContent.add(Box.createVerticalStrut(15));

        JPanel row2 = new JPanel(new GridLayout(1, 2, 15, 0));
        row2.setBackground(Color.WHITE);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        
        JPanel catPanel = new JPanel(new BorderLayout()); catPanel.setBackground(Color.WHITE);
        catPanel.add(createLabel("Category"), BorderLayout.NORTH);
        cbCategory = new JComboBox<>(new String[]{"Parts / Inventory", "Equipment Problem", "Customer Issue", "Schedule Conflict"});
        catPanel.add(cbCategory, BorderLayout.CENTER);
        
        JPanel priPanel = new JPanel(new BorderLayout()); priPanel.setBackground(Color.WHITE);
        priPanel.add(createLabel("Priority"), BorderLayout.NORTH);
        cbPriority = new JComboBox<>(new String[]{"Low", "Medium", "High", "Urgent"});
        cbPriority.setSelectedItem("Medium");
        priPanel.add(cbPriority, BorderLayout.CENTER);
        
        row2.add(catPanel); row2.add(priPanel);
        formContent.add(row2);
        formContent.add(Box.createVerticalStrut(15));

        formContent.add(createLabel("Related Appointment (optional)"));
        cbAppointment = new JComboBox<>();
        cbAppointment.addItem("-- None --");
        for (Appointment a : AppointmentService.findByTechnician(me.getUserId())) {
            cbAppointment.addItem(a.getAppointmentId() + " — " + a.getServiceType() + " (" + a.getDateTime().toLocalDate() + ")");
        }
        cbAppointment.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        formContent.add(cbAppointment);
        formContent.add(Box.createVerticalStrut(15));

        formContent.add(createLabel("Description"));
        taDescription = new JTextArea(5, 20);
        taDescription.setLineWrap(true); taDescription.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(taDescription);
        formContent.add(scrollDesc);
        formContent.add(Box.createVerticalStrut(20));

        JPanel formActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        formActions.setBackground(Color.WHITE);
        JButton btnSubmit = createModernButton("Submit Request", true);
        btnSubmit.addActionListener(e -> submitRequest());
        JButton btnClear = createModernButton("Clear Form", false);
        btnClear.setPreferredSize(new Dimension(120, 40));
        btnClear.addActionListener(e -> { tfSubject.setText(""); taDescription.setText(""); cbCategory.setSelectedIndex(0); cbAppointment.setSelectedIndex(0); });
        
        formActions.add(btnSubmit); formActions.add(btnClear);
        formContent.add(formActions);

        formCard.add(formContent, BorderLayout.CENTER);
        splitPanel.add(formCard);

        // right side, history card
        JPanel historyCard = createCardBase();
        historyCard.setLayout(new BorderLayout());
        
        JPanel histHead = new JPanel(new GridLayout(2, 1));
        histHead.setBackground(Color.WHITE);
        histHead.setBorder(new EmptyBorder(0, 0, 15, 0));
        JLabel histTitle = new JLabel("My Recent Submissions");
        histTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel histSub = new JLabel("Status updates from manager");
        histSub.setForeground(Color.GRAY);
        histHead.add(histTitle); histHead.add(histSub);
        historyCard.add(histHead, BorderLayout.NORTH);

        historyList = new JPanel();
        historyList.setLayout(new BoxLayout(historyList, BoxLayout.Y_AXIS));
        historyList.setBackground(Color.WHITE);

        JScrollPane histScroll = new JScrollPane(historyList);
        histScroll.setBorder(null);
        historyCard.add(histScroll, BorderLayout.CENTER);

        splitPanel.add(historyCard);

        add(splitPanel, BorderLayout.CENTER);
    }

    // submit new issue to manager
    private void submitRequest() {
        if (tfSubject.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a subject.", "Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Issue newIssue = new Issue(
            IssueService.generateNewId(), me.getUserId(), tfSubject.getText(),
            (String) cbCategory.getSelectedItem(), (String) cbPriority.getSelectedItem(),
            (String) cbAppointment.getSelectedItem(), taDescription.getText()
        );
        
        IssueService.add(newIssue);
        JOptionPane.showMessageDialog(this, "Issue submitted to the Manager!", "Success", JOptionPane.INFORMATION_MESSAGE);
        
        tfSubject.setText(""); taDescription.setText(""); cbCategory.setSelectedIndex(0); cbAppointment.setSelectedIndex(0);
        refreshHistory(); // Instantly update the right side!
    }

    // refresh history list
    public void refreshHistory() {
        historyList.removeAll();
        for (Issue i : IssueService.findByTechnician(me.getUserId())) {
            Color bg = Color.WHITE, fg = Color.DARK_GRAY;
            switch(i.getStatus()) {
                case "OPEN": bg = new Color(255, 245, 220); fg = new Color(150, 80, 0); break;
                case "URGENT": bg = new Color(255, 230, 230); fg = new Color(180, 40, 40); break;
                case "RESOLVED": bg = new Color(230, 255, 240); fg = new Color(0, 100, 50); break;
                case "CLOSED": bg = new Color(240, 240, 245); fg = new Color(100, 100, 110); break;
            }
            historyList.add(createHistoryItem(
                i.getIssueId() + " — " + i.getCategory(), i.getStatus(), bg, fg,
                i.getSubject(), "Submitted " + i.getSubmittedAt().format(DateTimeFormatter.ofPattern("dd MMM HH:mm")), i.getManagerReply()
            ));
            historyList.add(Box.createVerticalStrut(10));
        }
        historyList.revalidate(); 
        historyList.repaint();
    }

    private JPanel createCardBase() {
        JPanel p = new JPanel(); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(230, 230, 230)), new EmptyBorder(20, 20, 20, 20)));
        return p;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(Color.DARK_GRAY); l.setBorder(new EmptyBorder(0, 0, 5, 0)); return l;
    }

    private JPanel createHistoryItem(String topLeft, String badge, Color bg, Color fg, String subject, String meta, String reply) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setBackground(bg);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(bg.darker()), new EmptyBorder(15, 15, 15, 15)));

        JPanel head = new JPanel(new BorderLayout()); head.setBackground(bg);
        JLabel tl = new JLabel(topLeft); tl.setFont(new Font("SansSerif", Font.BOLD, 13)); tl.setForeground(fg);
        
        JLabel bdg = new JLabel(" " + badge + " ", SwingConstants.CENTER); 
        bdg.setOpaque(true); bdg.setBackground(fg); bdg.setForeground(Color.WHITE); bdg.setFont(new Font("SansSerif", Font.BOLD, 10));
        
        head.add(tl, BorderLayout.WEST); head.add(bdg, BorderLayout.EAST);
        p.add(head, BorderLayout.NORTH);

        JPanel body = new JPanel(); body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS)); body.setBackground(bg);
        JLabel s = new JLabel(subject); s.setFont(new Font("SansSerif", Font.PLAIN, 14)); s.setForeground(Color.DARK_GRAY);
        JLabel m = new JLabel(meta); m.setFont(new Font("SansSerif", Font.PLAIN, 11)); m.setForeground(Color.GRAY);
        body.add(s); body.add(Box.createVerticalStrut(5)); body.add(m);
        p.add(body, BorderLayout.CENTER);

        JLabel r = new JLabel(reply); r.setFont(new Font("SansSerif", Font.ITALIC, 12)); r.setForeground(fg);
        p.add(r, BorderLayout.SOUTH);

        return p;
    }

    private JButton createModernButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(150, 40));
        if(primary) { btn.setBackground(new Color(30, 40, 55)); btn.setForeground(Color.WHITE); } 
        else { btn.setBackground(Color.WHITE); btn.setForeground(Color.DARK_GRAY); btn.setBorder(new LineBorder(Color.LIGHT_GRAY)); btn.setBorderPainted(true); }
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); return btn;
    }
}