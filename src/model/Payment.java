package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


// represent a payment for a completed appointment by customer
// generate receipt
public class Payment {

    public static final DateTimeFormatter DT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String paymentId;
    private String appointmentId;
    private double amount;
    private LocalDateTime paymentDate;
    private String method;

    // creating a new payment or loading from payments.txt
    public Payment(String paymentId, String appointmentId, double amount,
                   LocalDateTime paymentDate, String method) {
        this.paymentId = paymentId;
        this.appointmentId = appointmentId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.method = method;
    }

    // generate receipt
    // taking all the names from other classes
    public String generateReceipt(String customerName, String technicianName,
            String counterStaffName, String serviceType, String carPlate) {
    	StringBuilder sb = new StringBuilder();
    	sb.append("===========================================\n");
    	sb.append("       APU AUTOMOTIVE SERVICE CENTRE       \n");
    	sb.append("              OFFICIAL RECEIPT             \n");
    	sb.append("===========================================\n");
    	sb.append("Receipt No   : ").append(paymentId).append('\n');
    	sb.append("Appointment  : ").append(appointmentId).append('\n');
    	sb.append("Date / Time  : ").append(paymentDate.format(DT_FORMAT)).append('\n');
    	sb.append("-------------------------------------------\n");
    	sb.append("Customer     : ").append(customerName).append('\n');
    	sb.append("Vehicle Plate: ").append(carPlate).append('\n'); 
    	sb.append("Technician   : ").append(technicianName).append('\n');
    	sb.append("Cashier      : ").append(counterStaffName).append('\n');
    	sb.append("Service Type : ").append(serviceType).append('\n');
    	sb.append("Payment      : ").append(method).append('\n');
    	sb.append("-------------------------------------------\n");
    	sb.append(String.format("TOTAL PAID   : RM %.2f%n", amount));
    	sb.append("===========================================\n");
    	sb.append("    Thank you for choosing APU - ASC!      \n");
    	sb.append("===========================================\n");
    	return sb.toString();
}

    // keeping the format with two decimals for ringgit values
    public String toFileString() {
        return String.join("|", paymentId, appointmentId,
                String.format("%.2f", amount),
                paymentDate.format(DT_FORMAT), method);
    }

    // parsing the double value back from the text file line
    public static Payment fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 5) return null;
        return new Payment(p[0], p[1], Double.parseDouble(p[2]),
                LocalDateTime.parse(p[3], DT_FORMAT), p[4]);
    }

    public String getPaymentId()          { return paymentId; }
    public String getAppointmentId()      { return appointmentId; }
    public double getAmount()             { return amount; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public String getMethod()             { return method; }
}