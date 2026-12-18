package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


// represent a single service appoinment in the system
// store all details

public class Appointment {

    // these variables are static final, and are constant rules for the whole system
    // avoid accidentally typos
    public static final String STATUS_SCHEDULED = "SCHEDULED";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_PAID = "PAID";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";

    public static final String SERVICE_NORMAL = "NORMAL";
    public static final String SERVICE_MAJOR  = "MAJOR";

    // set the date time format
    public static final DateTimeFormatter DT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // private variables to keep the appointment data safe
    private String appointmentId;
    private String customerId;
    private String technicianId;
    private String counterStaffId;
    private String serviceType;
    private LocalDateTime dateTime;
    private String status;
    private String technicianFeedback;
    private String customerComment;
    private String carPlate;

    // this used when my file manager reads a line from appointments.txt
    // it takes all the raw pieces of text and rebuilds them into a proper java object
    public Appointment(String appointmentId, String customerId, String technicianId,
            String counterStaffId, String serviceType, LocalDateTime dateTime,
            String status, String technicianFeedback, String customerComment, String carPlate) {
    		this.appointmentId = appointmentId;
    		this.customerId = customerId;
    		this.technicianId = technicianId;
    		this.counterStaffId = counterStaffId;
    		this.serviceType = serviceType;
    		this.dateTime = dateTime;
    		this.status = status;
        
        // check to turn null values into empty strings so it won't crash the UI
    		this.technicianFeedback = technicianFeedback == null ? "" : technicianFeedback;
            this.customerComment = customerComment == null ? "" : customerComment;
            this.carPlate = carPlate == null || carPlate.isEmpty() ? "Unknown" : carPlate;
    }

    // find how long the appointment will take
    // if service type is MAJOR then return 3 hours if not then return as 1 hour(normal service)
    public int getDurationHours() {
        return SERVICE_MAJOR.equals(serviceType) ? 3 : 1;
    }
    
    // this calculates the exact end time by adding the duration hours to the start time
    // very useful for the checking if the mechanic is double booked
    public LocalDateTime getEndTime() { return dateTime.plusHours(getDurationHours()); }

    // update the status and save the mechanic's notes at the exact same time
    public void markCompleted(String feedback) {
        this.status = STATUS_COMPLETED;
        this.technicianFeedback = feedback == null ? "" : feedback;
    }
    
    // updates the status to PAID once the counter staff collects the money
    public void markPaid() { this.status = STATUS_PAID; }

    // checks if the job is done or paid
    // helps filter the tables so staff only sees jobs that are ready for payment
    public boolean isCompletedOrPaid() {
        return STATUS_COMPLETED.equals(status) || STATUS_PAID.equals(status);
    }

    // prepares the object to be saved back into the text file
    public String toFileString() {
        return String.join("|",
                appointmentId, customerId, technicianId, counterStaffId, serviceType,
                dateTime.format(DT_FORMAT), status,
                escape(technicianFeedback), escape(customerComment), escape(carPlate));
    } // we use | to separate data
    
    // safety feature to stop text file corruption
    // if a customer types | in their comment then it will break my system
    // this swaps | they typed into a / instead
    private static String escape(String s) {
        return s == null ? "" : s.replace('|', '/');
    }

    // this is the reverse process of toFileString
    // it takes a raw line from the text file and cuts it up using the |
    // then it converts the string date back into a real local date time object
    public static Appointment fromFileString(String line) {
    	String[] p = line.split("\\|", -1);
        if (p.length < 9) return null;
        
        String plate = p.length > 9 ? p[9] : "Unknown"; 
        
        return new Appointment(p[0], p[1], p[2], p[3], p[4],
                LocalDateTime.parse(p[5], DT_FORMAT), p[6], p[7], p[8], plate);
    }

    // getters and setters below
    public String getAppointmentId()      { return appointmentId; }
    public String getCustomerId()         { return customerId; }
    public String getTechnicianId()       { return technicianId; }
    public String getCounterStaffId()     { return counterStaffId; }
    public String getServiceType()        { return serviceType; }
    public LocalDateTime getDateTime()    { return dateTime; }
    public String getStatus()             { return status; }
    public String getTechnicianFeedback() { return technicianFeedback; }
    public String getCustomerComment()    { return customerComment; }
    public String getCarPlate()           { return carPlate; }

    public void setStatus(String status) { this.status = status; }
    public void setTechnicianFeedback(String f) { this.technicianFeedback = f == null ? "" : f; }
    public void setCustomerComment(String c)    { this.customerComment    = c == null ? "" : c; }
    public void setTechnicianId(String id)      { this.technicianId = id; }
    public void setDateTime(LocalDateTime dt)   { this.dateTime = dt; }
    public void setServiceType(String t)        { this.serviceType = t; }
    public void setCarPlate(String cp)          { this.carPlate = cp; }

	public void setCounterStaffId(String counterStaffId) {
		this.counterStaffId = counterStaffId;
		
	}
}