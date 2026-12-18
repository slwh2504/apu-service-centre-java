package service;

import model.Issue;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// handle all data for issue or help request by technician
public class IssueService {
    
    private static final String FILE_NAME = "issues.txt"; 
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    // load all issue from text file
    public static List<Issue> loadAll() {
        List<Issue> list = new ArrayList<>();
        
        for (String line : FileManager.readAllLines(FILE_NAME)) {
            String[] parts = line.split("\\|");
            if (parts.length >= 10) {
                Issue i = new Issue(
                    parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], 
                    parts[6].replace("<br>", "\n")
                );
                i.setStatus(parts[7]);
                i.setManagerReply(parts[8].replace("<br>", "\n"));
                i.setSubmittedAt(LocalDateTime.parse(parts[9], FORMATTER));
                
                list.add(i);
            }
        }
        return list;
    }

    // save all issue back to text file with overwrite the whole file
    private static void saveAll(List<Issue> list) {
        List<String> lines = new ArrayList<>();
        for (Issue i : list) {
            String safeDescription = i.getDescription().replace("\n", "<br>");
            String safeReply = i.getManagerReply() != null ? i.getManagerReply().replace("\n", "<br>") : "";

            String line = String.join("|",
                    i.getIssueId(),
                    i.getTechnicianId(),
                    i.getSubject(),
                    i.getCategory(),
                    i.getPriority(),
                    i.getRelatedAppointment(),
                    safeDescription,
                    i.getStatus(),
                    safeReply,
                    i.getSubmittedAt().format(FORMATTER)
            );
            lines.add(line);
        }
        
        FileManager.writeAllLines(FILE_NAME, lines);
    }

    // generate new ID for issue
    public static String generateNewId() {
        List<Issue> list = loadAll();
        if (list.isEmpty()) return "ISS001";
        
        int maxId = 0;
        for (Issue i : list) {
            try {
                int num = Integer.parseInt(i.getIssueId().substring(3));
                if (num > maxId) maxId = num;
            } catch (Exception ignored) {}
        }
        return String.format("ISS%03d", maxId + 1);
    }

    // add new issue to file
    public static void add(Issue issue) {
        String safeDescription = issue.getDescription().replace("\n", "<br>");
        String safeReply = issue.getManagerReply() != null ? issue.getManagerReply().replace("\n", "<br>") : "";

        String line = String.join("|",
                issue.getIssueId(),
                issue.getTechnicianId(),
                issue.getSubject(),
                issue.getCategory(),
                issue.getPriority(),
                issue.getRelatedAppointment(),
                safeDescription,
                issue.getStatus(),
                safeReply,
                issue.getSubmittedAt().format(FORMATTER)
        );
        
        FileManager.appendLine(FILE_NAME, line);
    }

    // update existing issue
    public static void update(Issue updatedIssue) {
        List<Issue> list = loadAll();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getIssueId().equals(updatedIssue.getIssueId())) {
                list.set(i, updatedIssue);
                break;
            }
        }
        saveAll(list);
    }
    
    // find issues for specific technician
    public static List<Issue> findByTechnician(String techId) {
        return loadAll().stream()
                .filter(i -> i.getTechnicianId().equals(techId))
                .collect(Collectors.toList());
    }
}