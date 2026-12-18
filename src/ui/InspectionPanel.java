package ui;

import model.Appointment;
import model.Inspection;
import model.Technician;
import service.AppointmentService;
import service.InspectionService;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDateTime;


// Technician
// appear in Inspection Form page or My Assignment -> Start Job
// to perform inspection for appointment
public class InspectionPanel extends JPanel {

    private final Technician me;
    private final Runnable onBack; 
    private Appointment currentAppointment;

    private JLabel lblCurrentJob;
    private JCheckBox cbEngineOil, cbBrakes, cbTires, cbBattery, cbAirFilter, cbLights, cbCoolant, cbTransmission;
    private JRadioButton rbPending, rbInProgress, rbCompleted;
    private JTextArea taNotes;
    private JLabel lblSummary;

    public InspectionPanel(Technician me, Runnable onBack) {
        this.me = me;
        this.onBack = onBack;
        initializeUI();
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // top bar, title, back button and job label
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(new Color(250, 250, 250));
        
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setBackground(new Color(250, 250, 250));
        JLabel lblTitle = new JLabel("Vehicle Inspection Checklist");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        headerRow.add(lblTitle, BorderLayout.WEST);

        JButton btnBack = createModernButton("⬅ Back to Assignments", false);
        btnBack.setPreferredSize(new Dimension(200, 35));
        btnBack.addActionListener(e -> onBack.run());
        headerRow.add(btnBack, BorderLayout.EAST);
        
        lblCurrentJob = new JLabel("No job selected.");
        lblCurrentJob.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lblCurrentJob.setForeground(new Color(40, 80, 150)); 

        topPanel.add(headerRow, BorderLayout.NORTH);
        topPanel.add(lblCurrentJob, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // center panel
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(250, 250, 250));

        JPanel checklistPanel = createSectionPanel("8-Point Parts Inspection", "Tick each item once inspected/serviced");
        JPanel cbGrid = new JPanel(new GridLayout(4, 2, 10, 10));
        cbGrid.setBackground(Color.WHITE);

        cbEngineOil = createCheckbox("Engine Oil"); cbBrakes = createCheckbox("Brakes");
        cbTires = createCheckbox("Tires"); cbBattery = createCheckbox("Battery");
        cbAirFilter = createCheckbox("Air Filter"); cbLights = createCheckbox("Lights");
        cbCoolant = createCheckbox("Coolant"); cbTransmission = createCheckbox("Transmission");

        cbGrid.add(cbEngineOil); cbGrid.add(cbBrakes); cbGrid.add(cbTires); cbGrid.add(cbBattery);
        cbGrid.add(cbAirFilter); cbGrid.add(cbLights); cbGrid.add(cbCoolant); cbGrid.add(cbTransmission);
        checklistPanel.add(cbGrid, BorderLayout.CENTER);
        centerPanel.add(checklistPanel);
        centerPanel.add(Box.createVerticalStrut(15));

        // progress status(radio button)
        JPanel statusPanel = createSectionPanel("Progress Status", null);
        JPanel rbRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        rbRow.setBackground(Color.WHITE);

        rbPending = createRadio("PENDING", true);
        rbInProgress = createRadio("IN_PROGRESS", false);
        rbCompleted = createRadio("COMPLETED", false);
        
        ButtonGroup statusGroup = new ButtonGroup();
        statusGroup.add(rbPending); statusGroup.add(rbInProgress); statusGroup.add(rbCompleted);
        
        rbRow.add(rbPending); rbRow.add(rbInProgress); rbRow.add(rbCompleted);
        statusPanel.add(rbRow, BorderLayout.CENTER);
        centerPanel.add(statusPanel);
        centerPanel.add(Box.createVerticalStrut(15));

        // notes
        JPanel notesPanel = createSectionPanel("Inspection Notes & Feedback", "These notes will be linked directly to the main work order.");
        taNotes = new JTextArea(4, 40);
        taNotes.setLineWrap(true); taNotes.setWrapStyleWord(true);
        taNotes.setFont(new Font("SansSerif", Font.PLAIN, 14));
        taNotes.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JScrollPane notesScroll = new JScrollPane(taNotes);
        notesScroll.setBorder(new LineBorder(new Color(220, 220, 220)));
        notesPanel.add(notesScroll, BorderLayout.CENTER);

        lblSummary = new JLabel(" ");
        lblSummary.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblSummary.setForeground(Color.GRAY);
        notesPanel.add(lblSummary, BorderLayout.SOUTH);
        
        centerPanel.add(notesPanel);
        add(centerPanel, BorderLayout.CENTER);

        // bottom, save button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(250, 250, 250));
        JButton btnSave = createModernButton("Save Inspection & Update Job", true);
        btnSave.setPreferredSize(new Dimension(240, 40));
        btnSave.addActionListener(e -> saveInspection());
        buttonPanel.add(btnSave);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // call by assignment panel
    public void loadAppointment(Appointment a) {
        this.currentAppointment = a;
        lblCurrentJob.setText("<html><b>Current Job:</b> " + a.getAppointmentId() + " — <b>Vehicle:</b> <font color='black'>" + a.getCarPlate() + "</font> (" + UserService.displayName(a.getCustomerId()) + " / " + a.getServiceType() + " Service)</html>");
        
        Inspection ins = InspectionService.getOrCreate(a.getAppointmentId());
        cbEngineOil.setSelected(ins.isEngineOil()); cbBrakes.setSelected(ins.isBrakes());
        cbTires.setSelected(ins.isTires()); cbBattery.setSelected(ins.isBattery());
        cbAirFilter.setSelected(ins.isAirFilter()); cbLights.setSelected(ins.isLights());
        cbCoolant.setSelected(ins.isCoolant()); cbTransmission.setSelected(ins.isTransmission());

        switch (ins.getStatus()) {
            case Inspection.STATUS_IN_PROGRESS: rbInProgress.setSelected(true); break;
            case Inspection.STATUS_COMPLETED:   rbCompleted.setSelected(true); break;
            default:                            rbPending.setSelected(true);
        }
        taNotes.setText(ins.getNotes());
        updateSummary(ins);
    }

    // save inspection data
    private void saveInspection() {
        if (currentAppointment == null) return;
        
        String notes = taNotes.getText();
        if (notes.contains("|")) { JOptionPane.showMessageDialog(this, "'|' is not allowed in notes.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        
        String status = Inspection.STATUS_PENDING;
        if (rbInProgress.isSelected()) status = Inspection.STATUS_IN_PROGRESS;
        if (rbCompleted.isSelected())  status = Inspection.STATUS_COMPLETED;

        Inspection ins = InspectionService.getOrCreate(currentAppointment.getAppointmentId());
        ins.setEngineOil(cbEngineOil.isSelected()); ins.setBrakes(cbBrakes.isSelected());
        ins.setTires(cbTires.isSelected()); ins.setBattery(cbBattery.isSelected());
        ins.setAirFilter(cbAirFilter.isSelected()); ins.setLights(cbLights.isSelected());
        ins.setCoolant(cbCoolant.isSelected()); ins.setTransmission(cbTransmission.isSelected());
        ins.setStatus(status); ins.setNotes(notes); ins.setLastUpdated(java.time.LocalDateTime.now());
        InspectionService.update(ins);

        // auto sync appointment status
        boolean wasSynced = false;
        if (status.equals(Inspection.STATUS_COMPLETED)) {
            currentAppointment.markCompleted(notes); 
            AppointmentService.update(currentAppointment);
            wasSynced = true;
        } else if (status.equals(Inspection.STATUS_IN_PROGRESS) && currentAppointment.getStatus().equals("SCHEDULED")) {
            currentAppointment.setStatus("IN_PROGRESS");
            AppointmentService.update(currentAppointment);
        }

        updateSummary(ins);
        
        String message = "Inspection saved successfully.";
        if (wasSynced) {
            message += "\n✓ Work Order notes updated!";
        }
        
        JOptionPane.showMessageDialog(this, message, "Saved", JOptionPane.INFORMATION_MESSAGE);
        onBack.run(); // return to assignments list
    }

    // update summary label
    private void updateSummary(Inspection ins) {
        lblSummary.setText(String.format("  Items checked: %d / %d   |   Last updated: %s  ", ins.getCheckedCount(), ins.getTotalItems(), ins.getLastUpdated().format(Inspection.DT_FORMAT)));
    }

    // UI helper
    private JPanel createSectionPanel(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(230, 230, 230)), new EmptyBorder(15, 20, 15, 20)));
        JPanel header = new JPanel(new BorderLayout()); header.setBackground(Color.WHITE);
        JLabel lblTitle = new JLabel(title); lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16)); header.add(lblTitle, BorderLayout.NORTH);
        if (subtitle != null) { JLabel lblSub = new JLabel(subtitle); lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12)); lblSub.setForeground(Color.GRAY); header.add(lblSub, BorderLayout.SOUTH); }
        p.add(header, BorderLayout.NORTH);
        return p;
    }

    private JCheckBox createCheckbox(String text) {
        JCheckBox cb = new JCheckBox(text); cb.setBackground(Color.WHITE); cb.setFont(new Font("SansSerif", Font.PLAIN, 14)); cb.setFocusPainted(false); return cb;
    }

    private JRadioButton createRadio(String text, boolean selected) {
        JRadioButton rb = new JRadioButton(text, selected); rb.setBackground(Color.WHITE); rb.setFont(new Font("SansSerif", Font.BOLD, 13)); rb.setFocusPainted(false); return rb;
    }

    private JButton createModernButton(String text, boolean primary) {
        JButton btn = new JButton(text); btn.setFont(new Font("SansSerif", Font.BOLD, 13)); btn.setOpaque(true); btn.setContentAreaFilled(true); btn.setBorderPainted(false); btn.setFocusPainted(false);
        if(primary) { btn.setBackground(new Color(30, 40, 55)); btn.setForeground(Color.WHITE); } 
        else { btn.setBackground(Color.WHITE); btn.setForeground(Color.DARK_GRAY); btn.setBorder(new LineBorder(Color.LIGHT_GRAY)); btn.setBorderPainted(true); }
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); return btn;
    }
}