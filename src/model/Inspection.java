package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// represent vehicle inspection checklist in appointment

public class Inspection {

    // tracking the progress of the checklist
	// this is same with appoinment.java
    public static final String STATUS_PENDING     = "PENDING";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED   = "COMPLETED";
    
    // date format
    public static final DateTimeFormatter DT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String inspectionId;
    private String appointmentId;
    
    // using booleans for the car parts
    private boolean engineOil;
    private boolean brakes;
    private boolean tires;
    private boolean battery;
    private boolean airFilter;
    private boolean lights;
    private boolean coolant;
    private boolean transmission;
    
    private String status;
    private String notes;
    private LocalDateTime lastUpdated;

    // constructor loads from inspections.txt
    public Inspection(String inspectionId, String appointmentId,
                      boolean engineOil, boolean brakes, boolean tires, boolean battery,
                      boolean airFilter, boolean lights, boolean coolant, boolean transmission,
                      String status, String notes, LocalDateTime lastUpdated) {
        this.inspectionId = inspectionId;
        this.appointmentId = appointmentId;
        this.engineOil = engineOil;
        this.brakes = brakes;
        this.tires = tires;
        this.battery = battery;
        this.airFilter = airFilter;
        this.lights = lights;
        this.coolant = coolant;
        this.transmission = transmission;
        this.status = status;
        this.notes = notes == null ? "" : notes;
        this.lastUpdated = lastUpdated;
    }

    //Count of how many items are checked
    public int getCheckedCount() {
        int n = 0;
        if (engineOil) n++;
        if (brakes) n++;
        if (tires) n++;
        if (battery) n++;
        if (airFilter) n++;
        if (lights) n++;
        if (coolant) n++;
        if (transmission) n++;
        return n;
    }
    // just hardcoding 8 because there are exactly 8 parts in my checklist
    public int getTotalItems() { return 8; }

    // preparing the data to be saved straight into inspections.txt
    public String toFileString() {
        return String.join("|",
                inspectionId, appointmentId,
                String.valueOf(engineOil), String.valueOf(brakes),
                String.valueOf(tires), String.valueOf(battery),
                String.valueOf(airFilter), String.valueOf(lights),
                String.valueOf(coolant), String.valueOf(transmission),
                status, escape(notes),
                lastUpdated.format(DT_FORMAT));
    }
    // safety feature to stop text file corruption
    // if a customer types | in their comment then it will break my system
    // this swaps | they typed into a / instead
    private static String escape(String s) {
        return s == null ? "" : s.replace('|', '/');
    }

    // converting the line from text file back into boolean values
    public static Inspection fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 13) return null;
        return new Inspection(
                p[0], p[1],
                Boolean.parseBoolean(p[2]), Boolean.parseBoolean(p[3]),
                Boolean.parseBoolean(p[4]), Boolean.parseBoolean(p[5]),
                Boolean.parseBoolean(p[6]), Boolean.parseBoolean(p[7]),
                Boolean.parseBoolean(p[8]), Boolean.parseBoolean(p[9]),
                p[10], p[11], LocalDateTime.parse(p[12], DT_FORMAT));
    }

    // Getters
    public String getInspectionId()  { return inspectionId; }
    public String getAppointmentId() { return appointmentId; }
    public boolean isEngineOil()     { return engineOil; }
    public boolean isBrakes()        { return brakes; }
    public boolean isTires()         { return tires; }
    public boolean isBattery()       { return battery; }
    public boolean isAirFilter()     { return airFilter; }
    public boolean isLights()        { return lights; }
    public boolean isCoolant()       { return coolant; }
    public boolean isTransmission()  { return transmission; }
    public String getStatus()        { return status; }
    public String getNotes()         { return notes; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }

    // Setters
    public void setEngineOil(boolean v)    { this.engineOil = v; }
    public void setBrakes(boolean v)       { this.brakes = v; }
    public void setTires(boolean v)        { this.tires = v; }
    public void setBattery(boolean v)      { this.battery = v; }
    public void setAirFilter(boolean v)    { this.airFilter = v; }
    public void setLights(boolean v)       { this.lights = v; }
    public void setCoolant(boolean v)      { this.coolant = v; }
    public void setTransmission(boolean v) { this.transmission = v; }
    public void setStatus(String s)        { this.status = s; }
    public void setNotes(String n)         { this.notes = n == null ? "" : n; }
    public void setLastUpdated(LocalDateTime t) { this.lastUpdated = t; }
}