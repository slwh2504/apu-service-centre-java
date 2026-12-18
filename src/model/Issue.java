package model;

import java.time.LocalDateTime;


// represent a help or issue request by technician

public class Issue {
    private String issueId;
    private String technicianId;
    private String subject;
    private String category;
    private String priority;
    private String relatedAppointment;
    private String description;
    private String status; 
    private String managerReply;
    private LocalDateTime submittedAt;

    
    //constructor that used when technician create a new request
    public Issue(String issueId, String technicianId, String subject, String category, String priority, String relatedAppointment, String description) {
        this.issueId = issueId;
        this.technicianId = technicianId;
        this.subject = subject;
        this.category = category;
        this.priority = priority;
        this.relatedAppointment = relatedAppointment;
        this.description = description;
        this.status = priority.equals("Urgent") ? "URGENT" : "OPEN";
        this.managerReply = "No reply yet";
        this.submittedAt = LocalDateTime.now();
    }

    // Getters
    public String getIssueId() { return issueId; }
    public String getTechnicianId() { return technicianId; }
    public String getSubject() { return subject; }
    public String getCategory() { return category; }
    public String getPriority() { return priority; }
    public String getRelatedAppointment() { return relatedAppointment; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getManagerReply() { return managerReply; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }

    // Setters
    public void setStatus(String status) { this.status = status; }
    public void setManagerReply(String managerReply) { this.managerReply = managerReply; }
    
    // for file loading, when reading issues.txt, need to restore the original submittedAt
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; } 
}	