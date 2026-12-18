package ui;

import model.*;
import service.AppointmentService;
import service.InspectionService;
import service.PaymentService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

// Customer
// appear after logged in as customer
// home page for customer
public class CustomerHomePanel extends JPanel {

    private final Customer me;
    private final Consumer<String> nav;

    public CustomerHomePanel(Customer me, Consumer<String> nav) {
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

        // fetch all appointment to customer
        List<Appointment> myAppts = AppointmentService.loadAll().stream()
                .filter(a -> a.getCustomerId().equals(me.getUserId()))
                .sorted((a1, a2) -> a1.getDateTime().compareTo(a2.getDateTime()))
                .collect(Collectors.toList());

        List<Appointment> upcoming = myAppts.stream().filter(a -> a.getStatus().equals("SCHEDULED")).collect(Collectors.toList());
        
        List<Appointment> fullyCompleted = myAppts.stream().filter(a -> a.getStatus().equals("COMPLETED") || a.getStatus().equals("PAID")).collect(Collectors.toList());
        
        List<Appointment> activeOrPast = myAppts.stream().filter(a -> a.getStatus().equals("IN_PROGRESS") || a.getStatus().equals("COMPLETED") || a.getStatus().equals("PAID")).collect(Collectors.toList());

        Appointment nextAppt = upcoming.isEmpty() ? null : upcoming.get(0);
        Appointment lastCompleted = fullyCompleted.isEmpty() ? null : fullyCompleted.get(fullyCompleted.size() - 1);
        Appointment displayAppt = activeOrPast.isEmpty() ? null : activeOrPast.get(activeOrPast.size() - 1);

        double totalSpent = 0.0;
        int paidCount = 0;
        List<Payment> allPayments = PaymentService.loadAll();
        for (Appointment a : fullyCompleted) {
            Payment p = allPayments.stream().filter(pay -> pay.getAppointmentId().equals(a.getAppointmentId())).findFirst().orElse(null);
            if (p != null) {
                totalSpent += p.getAmount();
                paidCount++;
            }
        }

        // header
        JPanel headerPanel = new JPanel(new BorderLayout(0, 5));
        headerPanel.setBackground(new Color(248, 245, 240));
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85));
        
        JLabel lblWelcome = new JLabel("Welcome back, " + me.getName());
        lblWelcome.setFont(new Font("Baskerville Old Face", Font.BOLD, 32)); 
        headerPanel.add(lblWelcome, BorderLayout.NORTH);

        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));
        JLabel lblDateRole = new JLabel("System Role: CUSTOMER • " + dateStr);
        lblDateRole.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblDateRole.setForeground(Color.GRAY);
        headerPanel.add(lblDateRole, BorderLayout.CENTER);
        
        String myCars = me.getRegisteredCars() == null || me.getRegisteredCars().isEmpty() ? "No cars registered yet" : me.getRegisteredCars();
        JLabel lblGarage = new JLabel("My Garage: " + myCars);
        lblGarage.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblGarage.setForeground(new Color(30, 80, 150));
        headerPanel.add(lblGarage, BorderLayout.SOUTH);
        
        mainContent.add(headerPanel);
        mainContent.add(Box.createVerticalStrut(20));

        // upcoming appointment banner
        if (nextAppt != null) {
            JPanel banner = new JPanel(new BorderLayout());
            banner.setBackground(new Color(30, 50, 120)); 
            banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
            banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 8, 0, 0, new Color(240, 200, 50)),
                new EmptyBorder(15, 20, 15, 20)
            ));

            JPanel bInfo = new JPanel(new GridLayout(3, 1));
            bInfo.setBackground(new Color(30, 50, 120));
            
            JLabel bTop = new JLabel("UPCOMING APPOINTMENT");
            bTop.setFont(new Font("SansSerif", Font.BOLD, 10));
            bTop.setForeground(new Color(150, 170, 220));
            bInfo.add(bTop);

            String formattedDate = nextAppt.getDateTime().format(DateTimeFormatter.ofPattern("EEE, dd MMM 'at' h:mm a"));
            JLabel bMid = new JLabel(nextAppt.getServiceType() + " Service • " + formattedDate);
            bMid.setFont(new Font("SansSerif", Font.BOLD, 20));
            bMid.setForeground(Color.WHITE);
            bInfo.add(bMid);

            String techName = UserService.displayName(nextAppt.getTechnicianId());
            JLabel bBot = new JLabel("Vehicle: " + nextAppt.getCarPlate() + " • Tech: " + techName); // Added Car Plate
            bBot.setFont(new Font("SansSerif", Font.PLAIN, 12));
            bBot.setForeground(new Color(200, 210, 230));
            bInfo.add(bBot);
            banner.add(bInfo, BorderLayout.CENTER);

            JPanel bRight = new JPanel(new GridLayout(2, 1, 0, 10));
            bRight.setBackground(new Color(30, 50, 120));
            
            long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), nextAppt.getDateTime().toLocalDate());
            String daysStr = daysUntil == 0 ? "Today" : (daysUntil == 1 ? "in 1 day" : "in " + daysUntil + " days");
            JLabel lblBadge = new JLabel(daysStr, SwingConstants.CENTER);
            lblBadge.setOpaque(true);
            lblBadge.setBackground(new Color(240, 200, 50));
            lblBadge.setForeground(Color.BLACK);
            lblBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
            bRight.add(lblBadge);

            JButton btnDetails = new JButton("View Details →");
            btnDetails.setUI(new javax.swing.plaf.basic.BasicButtonUI());
            btnDetails.setBackground(Color.WHITE);
            btnDetails.setForeground(new Color(30, 50, 120));
            btnDetails.setFont(new Font("SansSerif", Font.BOLD, 12));
            btnDetails.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnDetails.addActionListener(e -> nav.accept("HISTORY"));
            bRight.add(btnDetails);

            banner.add(bRight, BorderLayout.EAST);
            mainContent.add(banner);
            mainContent.add(Box.createVerticalStrut(20));
        }

        // stat card
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 15, 0));
        statsRow.setBackground(new Color(248, 245, 240));
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        statsRow.add(createStatCard("Services Completed", String.valueOf(fullyCompleted.size()), "since account creation", Color.GRAY));
        statsRow.add(createStatCard("Total Spent", String.format("RM %.2f", totalSpent), "across " + paidCount + " paid services", Color.GRAY));
        
        if (lastCompleted != null) {
            String lastDate = lastCompleted.getDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
            String techName = UserService.displayName(lastCompleted.getTechnicianId());
            statsRow.add(createStatCard("Last Service", lastDate, lastCompleted.getServiceType() + " • " + techName, Color.GRAY));
            
            LocalDate nextRec = lastCompleted.getDateTime().toLocalDate().plusMonths(6);
            long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), nextRec);
            String recSub = daysLeft > 0 ? "in " + daysLeft + " days" : "Due now!";
            statsRow.add(createStatCard("Next Recommended", nextRec.format(DateTimeFormatter.ofPattern("dd MMM yyyy")), recSub, new Color(40, 150, 80)));
        } else {
            statsRow.add(createStatCard("Last Service", "--", "No past records", Color.GRAY));
            statsRow.add(createStatCard("Next Recommended", "--", "--", Color.GRAY));
        }
        
        mainContent.add(statsRow);
        mainContent.add(Box.createVerticalStrut(25));

        // recent or current visit section
        if (displayAppt != null) {
            JPanel rvHead = new JPanel(new GridLayout(2, 1));
            rvHead.setBackground(new Color(248, 245, 240));
            rvHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            
            String sectionTitle = displayAppt.getStatus().equals("IN_PROGRESS") ? "Your Current Visit" : "Your Recent Visit";
            String sectionSub = displayAppt.getStatus().equals("IN_PROGRESS") ? "Live updates from the workshop floor" : "A summary of what we did last time — see full details in Service History";
            
            JLabel rTitle = new JLabel(sectionTitle); rTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
            JLabel rSub = new JLabel(sectionSub); rSub.setForeground(Color.GRAY);
            rvHead.add(rTitle); rvHead.add(rSub);
            mainContent.add(rvHead);
            mainContent.add(Box.createVerticalStrut(10));

            JPanel rvRow = new JPanel(new GridLayout(1, 2, 20, 0));
            rvRow.setBackground(new Color(248, 245, 240));

            // left side, receipt section
            JPanel receiptCard = createCardBase();
            receiptCard.setLayout(new BoxLayout(receiptCard, BoxLayout.Y_AXIS));
            
            String rcStatus = "";
            if (displayAppt.getStatus().equals("IN_PROGRESS")) rcStatus = "In Progress";
            else if (displayAppt.getStatus().equals("COMPLETED")) rcStatus = "Completed — Pending Payment";
            else rcStatus = "Paid & closed";

            String rcTitleTxt = displayAppt.getStatus().equals("IN_PROGRESS") ? "Service Details" : "Service Receipt";
            JLabel rcTitleLbl = new JLabel("<html><font size='5'><b>" + rcTitleTxt + " — " + displayAppt.getAppointmentId() + "</b></font><br><font color='gray'>" + rcStatus + "</font></html>");
            rcTitleLbl.setBorder(new EmptyBorder(0,0,15,0));
            rcTitleLbl.setAlignmentX(Component.LEFT_ALIGNMENT); 
            receiptCard.add(rcTitleLbl);
            
            Payment p = allPayments.stream().filter(pay -> pay.getAppointmentId().equals(displayAppt.getAppointmentId())).findFirst().orElse(null);
            String pMethod = p != null ? p.getMethod() : "--"; 
            String pAmt = p != null ? String.format("RM %.2f", p.getAmount()) : "--";
            
            String cName = UserService.displayName(displayAppt.getCounterStaffId()); 
            String tName = UserService.displayName(displayAppt.getTechnicianId());
            String lDate = displayAppt.getDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy • hh:mm a"));
            String sType = displayAppt.getServiceType() + (displayAppt.getServiceType().equals("NORMAL") ? " (1 hour)" : " (3 hours)");

            receiptCard.add(createReceiptRow("Vehicle Plate", displayAppt.getCarPlate())); 
            receiptCard.add(createReceiptRow("Service", sType));
            receiptCard.add(createReceiptRow("Date", lDate));
            receiptCard.add(createReceiptRow("Technician", tName));
            receiptCard.add(createReceiptRow("Counter staff", cName));
            receiptCard.add(createReceiptRow("Payment method", pMethod));
            receiptCard.add(Box.createVerticalStrut(15));
            
            JPanel totalRow = new JPanel(new BorderLayout()); 
            totalRow.setBackground(Color.WHITE);
            totalRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            totalRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel lblTot = new JLabel("Total Paid"); lblTot.setFont(new Font("SansSerif", Font.BOLD, 16));
            JLabel lblAmt = new JLabel(pAmt); lblAmt.setFont(new Font("SansSerif", Font.BOLD, 18));
            totalRow.add(lblTot, BorderLayout.WEST); totalRow.add(lblAmt, BorderLayout.EAST);
            receiptCard.add(totalRow);
            
            receiptCard.add(Box.createVerticalGlue()); 
            
            rvRow.add(receiptCard);

            // right side, inspection section
            JPanel inspectionCard = createCardBase();
            inspectionCard.setLayout(new BoxLayout(inspectionCard, BoxLayout.Y_AXIS));
            
            Inspection ins = InspectionService.getOrCreate(displayAppt.getAppointmentId());
            int chkCount = ins.getCheckedCount();
            
            JPanel insHead = new JPanel(new BorderLayout()); 
            insHead.setBackground(Color.WHITE);
            insHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
            insHead.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            JLabel insTitle = new JLabel("<html><font size='5'><b>Vehicle Inspection</b></font><br><font color='gray'>" + chkCount + " of 8 items checked • " + ins.getStatus() + "</font></html>");
            JLabel insBadge = new JLabel("  " + chkCount + " / 8  ", SwingConstants.CENTER);
            insBadge.setOpaque(true); 
            insBadge.setBackground(new Color(225, 245, 225)); 
            insBadge.setForeground(new Color(30, 120, 60));
            insBadge.setFont(new Font("SansSerif", Font.BOLD, 13));
            
            insHead.add(insTitle, BorderLayout.WEST); 
            insHead.add(insBadge, BorderLayout.EAST);
            inspectionCard.add(insHead);
            
            inspectionCard.add(Box.createVerticalStrut(20));
            
            JPanel insGrid = new JPanel(new GridLayout(4, 2, 10, 12)); 
            insGrid.setBackground(Color.WHITE);
            insGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110)); 
            insGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            insGrid.add(createCheckItem("Engine Oil", ins.isEngineOil())); 
            insGrid.add(createCheckItem("Air Filter", ins.isAirFilter()));
            insGrid.add(createCheckItem("Brakes", ins.isBrakes())); 
            insGrid.add(createCheckItem("Lights", ins.isLights()));
            insGrid.add(createCheckItem("Tires", ins.isTires())); 
            insGrid.add(createCheckItem("Coolant", ins.isCoolant()));
            insGrid.add(createCheckItem("Battery", ins.isBattery())); 
            insGrid.add(createCheckItem("Transmission", ins.isTransmission()));
            inspectionCard.add(insGrid);
            
            inspectionCard.add(Box.createVerticalStrut(25));
            
            JPanel insBot = new JPanel(new BorderLayout()); 
            insBot.setBackground(Color.WHITE);
            insBot.setAlignmentX(Component.LEFT_ALIGNMENT);
            insBot.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            
            JLabel lblNotes = new JLabel("<html><b>Technician's note:</b><br><font color='#333333'><i>\"" + (ins.getNotes().isEmpty() ? "No issues found / Pending." : ins.getNotes()) + "\"</i></font></html>");
            lblNotes.setFont(new Font("SansSerif", Font.PLAIN, 13));
            insBot.add(lblNotes, BorderLayout.CENTER);
            inspectionCard.add(insBot);
            
            inspectionCard.add(Box.createVerticalGlue());

            rvRow.add(inspectionCard);
            mainContent.add(rvRow);
        }

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createCardBase() {
        JPanel p = new JPanel(); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(230, 230, 230)), new EmptyBorder(20, 20, 20, 20)));
        return p;
    }

    private JPanel createStatCard(String title, String val, String sub, Color subColor) {
        JPanel p = createCardBase();
        p.setLayout(new BorderLayout());
        JLabel t = new JLabel(title); t.setForeground(Color.GRAY); t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JLabel v = new JLabel(val); v.setFont(new Font("SansSerif", Font.BOLD, 24)); v.setForeground(Color.BLACK);
        JLabel s = new JLabel(sub); s.setFont(new Font("SansSerif", Font.PLAIN, 11)); s.setForeground(subColor);
        p.add(t, BorderLayout.NORTH); p.add(v, BorderLayout.CENTER); p.add(s, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createReceiptRow(String label, String value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE); 
        p.setBorder(new EmptyBorder(4, 0, 4, 0));
        
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28)); 
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel l = new JLabel(label); l.setForeground(Color.GRAY); l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JLabel v = new JLabel(value); v.setFont(new Font("SansSerif", Font.BOLD, 13));
        p.add(l, BorderLayout.WEST); p.add(v, BorderLayout.EAST);
        return p;
    }
    
    private JLabel createCheckItem(String name, boolean checked) {
        String icon = checked ? "<font color='green'>✔</font>" : "<font color='red'>✖</font>";
        JLabel l = new JLabel("<html>" + icon + " &nbsp; " + name + "</html>");
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return l;
    }
}