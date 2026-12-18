package service;

import model.Inspection;
import java.time.LocalDateTime;
import java.util.*;


//handle all data for inspection
public class InspectionService {

    private static final String FILE = "inspections.txt";

    //load all inspections from text file
    public static List<Inspection> loadAll() {
        List<Inspection> out = new ArrayList<>();
        for (String line : FileManager.readAllLines(FILE)) {
            Inspection i = Inspection.fromFileString(line);
            if (i != null) out.add(i);
        }
        return out;
    }

    // overwrite all inspections back to file
    // used when updating an inspection
    public static void saveAll(List<Inspection> list) {
        List<String> lines = new ArrayList<>();
        for (Inspection i : list) lines.add(i.toFileString());
        FileManager.writeAllLines(FILE, lines);
    }

    // append a new inspection to the bottom of the file
    //used when creating a new inspection
    public static void add(Inspection i) {
    	FileManager.appendLine(FILE, i.toFileString() + "\n");
    }

    // update existing inspection
    public static void update(Inspection updated) {
        List<Inspection> all = loadAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getInspectionId().equals(updated.getInspectionId())) {
                all.set(i, updated);
                saveAll(all);
                return;
            }
        }
    }

    // uses the appointment ID to find the matching checklist
    public static Inspection findByAppointment(String appointmentId) {
        for (Inspection i : loadAll()) {
            if (i.getAppointmentId().equals(appointmentId)) return i;
        }
        return null;
    }


    // if doesn't have a checklist then automatically builds an empty one
    // no need manually create blank checklists every time an appointment is booked
    public static Inspection getOrCreate(String appointmentId) {
        Inspection existing = findByAppointment(appointmentId);
        if (existing != null) return existing;
        Inspection fresh = new Inspection(
                generateNewId(), appointmentId,
                false, false, false, false, false, false, false, false,
                Inspection.STATUS_PENDING, "", LocalDateTime.now());
        add(fresh);
        return fresh;
    }

    // auto increments the ID by finding the highest number ID
    public static String generateNewId() {
        int max = 0;
        for (Inspection i : loadAll()) {
            try {
                int n = Integer.parseInt(i.getInspectionId().substring(3));
                if (n > max) max = n;
            } catch (Exception ignored) {}
        }
        return String.format("INS%04d", max + 1);
    }
}