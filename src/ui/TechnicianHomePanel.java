package ui;

import model.Appointment;
import model.Issue;
import model.Technician;
import service.AppointmentService;
import service.IssueService;
import service.UserService;


import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

// Technician
// appear after logged in as technician
// technician home page, show stats, upcoming jobs, notification
public class TechnicianHomePanel extends JPanel {

    private final Technician me;
    private final Consumer<String> nav;

    public TechnicianHomePanel(Technician me, Consumer<String> nav) {
        this.me = me;
        this.nav = nav;
        initializeUI();
    }

    private void initializeUI() {
        setBackground(new Color(248, 245, 240));
        setLayout(new BorderLayout());

        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(new Color(248, 245, 240));
        mainContent.setBorder(new EmptyBorder(30, 30, 30, 30));

        List<Appointment> myAppts = AppointmentService.findByTechnician(me.getUserId());
        
        myAppts.sort((a1, a2) -> a1.getDateTime().compareTo(a2.getDateTime()));

        List<Appointment> completed = myAppts.stream().filter(a -> a.getStatus().equals("COMPLETED") || a.getStatus().equals("PAID")).collect(Collectors.toList());
        List<Appointment> scheduled = myAppts.stream().filter(a -> a.getStatus().equals("SCHEDULED")).collect(Collectors.toList());
        Appointment inProgress = myAppts.stream().filter(a -> a.getStatus().equals("IN_PROGRESS")).findFirst().orElse(null);
        
        long jobsWithComments = completed.stream().filter(a -> a.getCustomerComment() != null && !a.getCustomerComment().isEmpty()).count();

        // header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 245, 240));
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblWelcome = new JLabel("Welcome back, " + me.getName());
        lblWelcome.setFont(new Font("SansSerif", Font.BOLD, 28)); 
        headerPanel.add(lblWelcome, BorderLayout.NORTH);

        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));
        int activeJobsCount = scheduled.size() + (inProgress != null ? 1 : 0);
        JLabel lblDateRole = new JLabel("Technician • " + dateStr + " • " + activeJobsCount + " active jobs");
        lblDateRole.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblDateRole.setForeground(Color.GRAY);
        headerPanel.add(lblDateRole, BorderLayout.SOUTH);
        
        mainContent.add(headerPanel);
        mainContent.add(Box.createVerticalStrut(25));

        // stat row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 15, 0));
        statsRow.setBackground(new Color(248, 245, 240));
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        statsRow.add(createStatCard("Assigned Jobs", String.valueOf(activeJobsCount), "Active queue", new Color(40, 80, 150)));
        
        String inProgText = inProgress != null ? inProgress.getAppointmentId() : "None";
        String inProgSub = inProgress != null ? UserService.displayName(inProgress.getCustomerId()) : "Ready for next";
        statsRow.add(createStatCard("In Progress", inProgText, inProgSub, new Color(220, 120, 0)));
        
        statsRow.add(createStatCard("Completed (All Time)", String.valueOf(completed.size()), "Finished services", new Color(40, 150, 80)));
        statsRow.add(createStatCard("Customer Comments", String.valueOf(jobsWithComments), "Total reviews received", new Color(200, 50, 50)));
        
        mainContent.add(statsRow);
        mainContent.add(Box.createVerticalStrut(25));

        // bottom split
        JPanel splitRow = new JPanel(new BorderLayout(20, 0));
        splitRow.setBackground(new Color(248, 245, 240));
        splitRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        // left, schedule 
        JPanel scheduleCard = createCardBase();
        scheduleCard.setLayout(new BoxLayout(scheduleCard, BoxLayout.Y_AXIS));
        
        JLabel sTitle = new JLabel("Your Schedule");
        sTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        sTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sSub = new JLabel("Your recent and upcoming appointments");
        sSub.setForeground(Color.GRAY);
        sSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        scheduleCard.add(sTitle); scheduleCard.add(sSub);
        scheduleCard.add(Box.createVerticalStrut(25));

        if (!completed.isEmpty()) scheduleCard.add(createTimelineItem(completed.get(completed.size() - 1), "DONE"));
        if (inProgress != null) scheduleCard.add(createTimelineItem(inProgress, "IN PROGRESS"));
        
        int addedSched = 0;
        for (Appointment a : scheduled) {
            scheduleCard.add(createTimelineItem(a, "UPCOMING"));
            addedSched++;
            if (addedSched >= 3) break; // Max 3 upcoming jobs
        }
        
        if (completed.isEmpty() && inProgress == null && scheduled.isEmpty()) {
            scheduleCard.add(new JLabel("No jobs assigned yet. Enjoy your break!"));
        }
        
        scheduleCard.add(Box.createVerticalGlue());
        
        // Open Button
        JButton btnOpen = new JButton("Go to Assignments Tab →");
        btnOpen.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnOpen.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnOpen.setBackground(new Color(30, 40, 55)); btnOpen.setForeground(Color.WHITE);
        btnOpen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnOpen.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        btnOpen.addActionListener(e -> nav.accept("ASSIGNMENTS"));
        scheduleCard.add(btnOpen);

        splitRow.add(scheduleCard, BorderLayout.CENTER);

        // right, notification
        JPanel notifCard = createCardBase();
        notifCard.setPreferredSize(new Dimension(300, 0));
        notifCard.setLayout(new BoxLayout(notifCard, BoxLayout.Y_AXIS));
        
        JLabel nTitle = new JLabel("Notifications"); nTitle.setFont(new Font("SansSerif", Font.BOLD, 18)); nTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel nSub = new JLabel("Things needing your attention"); nSub.setForeground(Color.GRAY); nSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        notifCard.add(nTitle); notifCard.add(nSub);
        notifCard.add(Box.createVerticalStrut(20));

        // feedback alert
        Appointment latestFeedback = completed.stream().filter(a -> a.getCustomerComment() != null && !a.getCustomerComment().isEmpty()).reduce((first, second) -> second).orElse(null);
        if (latestFeedback != null) {
            String fbText = UserService.displayName(latestFeedback.getCustomerId()) + " on " + latestFeedback.getAppointmentId() + ":\n\"" + latestFeedback.getCustomerComment() + "\"";
            notifCard.add(createNotifBox("New customer comment", fbText, new Color(235, 245, 255), new Color(180, 210, 250), new Color(30, 80, 180)));
            notifCard.add(Box.createVerticalStrut(15));
        }

        // major service alert
        Appointment nextMajor = scheduled.stream().filter(a -> a.getServiceType().equals("MAJOR")).findFirst().orElse(null);
        if (nextMajor != null) {
            String mjText = nextMajor.getAppointmentId() + " — " + UserService.displayName(nextMajor.getCustomerId());
            notifCard.add(createNotifBox("Major inspection due", mjText, new Color(255, 250, 230), new Color(240, 220, 150), new Color(150, 100, 20)));
            notifCard.add(Box.createVerticalStrut(15));
        }

        // 3. open issue alert
        List<Issue> myIssues = IssueService.findByTechnician(me.getUserId()).stream().filter(i -> i.getStatus().equals("OPEN") || i.getStatus().equals("URGENT")).collect(Collectors.toList());
        if (!myIssues.isEmpty()) {
            Issue firstIssue = myIssues.get(0);
            notifCard.add(createNotifBox("Open Issue Pending", firstIssue.getIssueId() + " (" + firstIssue.getCategory() + ")\nAwaiting manager response.", new Color(255, 235, 235), new Color(250, 180, 180), new Color(180, 40, 40)));
        } else {
            notifCard.add(createNotifBox("System Normal", "No open help requests.", new Color(245, 245, 245), new Color(220, 220, 220), Color.DARK_GRAY));
        }

        notifCard.add(Box.createVerticalGlue());
        splitRow.add(notifCard, BorderLayout.EAST);

        mainContent.add(splitRow);

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }


    private JPanel createCardBase() {
        JPanel p = new JPanel(); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(230, 230, 230)), new EmptyBorder(25, 25, 25, 25)));
        return p;
    }

    private JPanel createStatCard(String title, String val, String sub, Color accent) {
        JPanel p = new JPanel(); p.setBackground(Color.WHITE);
        p.setLayout(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 4, 0, 0, accent), BorderFactory.createCompoundBorder(new LineBorder(new Color(230, 230, 230)), new EmptyBorder(10, 15, 10, 15))));
        
        JLabel t = new JLabel(title); t.setForeground(Color.DARK_GRAY); t.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel v = new JLabel(val); v.setFont(new Font("SansSerif", Font.BOLD, 28)); v.setForeground(Color.BLACK);
        JLabel s = new JLabel(sub); s.setFont(new Font("SansSerif", Font.PLAIN, 11)); s.setForeground(Color.GRAY);
        
        p.add(t, BorderLayout.NORTH); p.add(v, BorderLayout.CENTER); p.add(s, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createTimelineItem(Appointment a, String badgeStatus) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        Color accent;
        if (badgeStatus.equals("DONE")) accent = new Color(40, 150, 80);
        else if (badgeStatus.equals("IN PROGRESS")) accent = new Color(200, 120, 40);
        else accent = Color.LIGHT_GRAY;

        p.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 4, 0, 0, accent),
            new EmptyBorder(5, 15, 15, 15) // Creates the gap between items
        ));

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);

        String timeStr = a.getDateTime().format(DateTimeFormatter.ofPattern("hh:mm a"));
        JLabel lblTitle = new JLabel("<html><b>" + timeStr + "</b> — " + a.getAppointmentId() + "</html>");
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        content.add(lblTitle, BorderLayout.NORTH);

        JLabel lblSub = new JLabel(UserService.displayName(a.getCustomerId()) + " • " + a.getServiceType() + " service");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(Color.GRAY);
        content.add(lblSub, BorderLayout.SOUTH);

        JLabel lblBadge = new JLabel(" " + badgeStatus + " ");
        lblBadge.setOpaque(true); lblBadge.setBackground(accent); lblBadge.setForeground(Color.WHITE);
        lblBadge.setFont(new Font("SansSerif", Font.BOLD, 10));
        
        p.add(content, BorderLayout.CENTER);
        p.add(lblBadge, BorderLayout.EAST);
        
        return p;
    }

    private JPanel createNotifBox(String title, String body, Color bg, Color border, Color textClr) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(bg);
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(border), new EmptyBorder(15, 15, 15, 15)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTitle.setForeground(textClr);
        p.add(lblTitle, BorderLayout.NORTH);

        // Support multiline text in notifications
        String formattedBody = body.replace("\n", "<br>");
        JLabel lblBody = new JLabel("<html>" + formattedBody + "</html>");
        lblBody.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblBody.setForeground(textClr);
        p.add(lblBody, BorderLayout.CENTER);

        return p;
    }
}