package service;

import model.*;
import java.util.*;

// handles all the money collection logic
public class PaymentService {

    private static final String FILE = "payments.txt";

    // load all payments from text file
    public static List<Payment> loadAll() {
        List<Payment> out = new ArrayList<>();
        for (String line : FileManager.readAllLines(FILE)) {
            Payment p = Payment.fromFileString(line);
            if (p != null) out.add(p);
        }
        return out;
    }

    // append new payment to file
    // used when staff collect payment from customer
    public static void add(Payment p) {
        FileManager.appendLine(FILE, p.toFileString());
    }
    // generates receipt ID
    public static String generateNewId() {
        int max = 0;
        for (Payment p : loadAll()) {
            try {
                int n = Integer.parseInt(p.getPaymentId().substring(1));
                if (n > max) max = n;
            } catch (Exception ignored) {}
        }
        return String.format("P%04d", max + 1);
    }

    // find all payments that made by specific customer
    // doing a cross referenc eand finds the appointment first and check if it belongs to the logged in customer
    public static List<Payment> findByCustomer(String customerId) {
        List<Payment> out = new ArrayList<>();
        for (Payment p : loadAll()) {
            Appointment a = AppointmentService.findById(p.getAppointmentId());
            if (a != null && a.getCustomerId().equals(customerId)) out.add(p);
        }
        return out;
    }

    // find all payments for a specific appointment
    public static Payment findByAppointment(String appointmentId) {
        for (Payment p : loadAll()) {
            if (p.getAppointmentId().equals(appointmentId)) return p;
        }
        return null;
    }

    // loops through all payments and sum it all
    public static double totalSpendByCustomer(String customerId) {
        double total = 0;
        for (Payment p : findByCustomer(customerId)) total += p.getAmount();
        return total;
    }
}