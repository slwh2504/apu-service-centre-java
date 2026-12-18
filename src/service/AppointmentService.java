package service;

import model.*;
import java.time.LocalDateTime;
import java.util.*;


// manages all the business logic for booking and updating the appointment
// handle loading appointment from appointments.txt
public class AppointmentService {

    private static final String FILE = "appointments.txt";

    // load all appointments from text file
    public static List<Appointment> loadAll() {
        List<Appointment> list = new ArrayList<>();
        for (String line : FileManager.readAllLines(FILE)) {
            Appointment a = Appointment.fromFileString(line);
            if (a != null) list.add(a);
        }
        return list;
    }

    // save all appointment to text file
    // this overwrite the whole file
    // used when updating appointment status, feedback and more
    public static void saveAll(List<Appointment> list) {
        List<String> lines = new ArrayList<>();
        for (Appointment a : list) lines.add(a.toFileString());
        FileManager.writeAllLines(FILE, lines);
    }

    // this append a new appointment at the bottom of text file
    // used then create a new appointment
    public static void add(Appointment a) {
        FileManager.appendLine(FILE, a.toFileString());
    }

    // find the exact appointment in list and replace the updated to it
    // ensure the file is always the latest data
    public static void update(Appointment updated) {
        List<Appointment> all = loadAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getAppointmentId().equals(updated.getAppointmentId())) {
                all.set(i, updated);
                saveAll(all);
                return;
            }
        }
    }

    // search specific appointment by ID
    // loop through all appointment
    public static Appointment findById(String id) {
        for (Appointment a : loadAll()) {
            if (a.getAppointmentId().equals(id)) return a;
        }
        return null;
    }

    // find those appointment belonging to the specific customer
    public static List<Appointment> findByCustomer(String customerId) {
        List<Appointment> out = new ArrayList<>();
        for (Appointment a : loadAll()) {
            if (a.getCustomerId().equals(customerId)) out.add(a);
        }
        return out;
    }

    // same as the block above, find those appointment belonging to the specific technician
    public static List<Appointment> findByTechnician(String techId) {
        List<Appointment> out = new ArrayList<>();
        for (Appointment a : loadAll()) {
            if (a.getTechnicianId().equals(techId)) out.add(a);
        }
        return out;
    }

    // find the highest appointment number
    public static String generateNewId() {
        int max = 0;
        for (Appointment a : loadAll()) {
            try {
                int n = Integer.parseInt(a.getAppointmentId().substring(1));
                if (n > max) max = n;
            } catch (Exception ignored) {}
        }
        return String.format("A%04d", max + 1);
    }

    // prevent double booking the mechanics
    // check the new appointment time overlaps with any of their existing jobs
    public static boolean isTechnicianAvailable(String technicianId,
                                                LocalDateTime start, int durationHours) {
        LocalDateTime end = start.plusHours(durationHours);
        for (Appointment a : findByTechnician(technicianId)) {
        	if (a.getStatus().equals("CANCELLED")) continue;
            LocalDateTime aStart = a.getDateTime();
            LocalDateTime aEnd   = a.getEndTime();
            if (aStart.isBefore(end) && aEnd.isAfter(start)) return false;
        }
        return true;
    }

    // loops through all the mechanics and runs the availability check above
    // returns a clean list of only the mechanics who are actually free to take the job
    public static List<User> findAvailableTechnicians(LocalDateTime start, int durationHours) {
        List<User> out = new ArrayList<>();
        for (User u : UserService.findByRole("TECHNICIAN")) {
            if (isTechnicianAvailable(u.getUserId(), start, durationHours)) out.add(u);
        }
        return out;
    }
}