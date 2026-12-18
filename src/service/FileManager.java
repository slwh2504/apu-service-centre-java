package service;

import java.io.*;
import java.util.*;

// Single Responsibility Principle
// to talk to the text files so other classes don't have to deal with try-catch blocks
// handle readling lines, writing lines, appending lines
// automatically create file if file missing
public class FileManager {

    // folder where all the text files store
    public static final String DATA_DIR = "data";

    // this prevent crashes if the txt files are missing
    // it checks if the data folder exists and if not it automatically creates it with blank files
    private static File ensureFile(String filename) {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, filename);
        if (!file.exists()) {
            try { file.createNewFile(); }
            catch (IOException e) { System.err.println("Could not create " + filename); }
        }
        return file;
    }

    // this method opens the file and reads every single line into a Java List
    //check to skip any blank lines so it won't break my system
    public static List<String> readAllLines(String filename) {
        File file = ensureFile(filename);
        List<String> out = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) out.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading " + filename + ": " + e.getMessage());
        }
        return out;
    }

    // this overwrites the txt file with a new list of strings
    // use when a user update their profile
    public static void writeAllLines(String filename, List<String> lines) {
        File file = ensureFile(filename);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, false))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing " + filename + ": " + e.getMessage());
        }
    }

    // use append so it won't overwrite the whole txt file
    // use when registering a new user or creating a new appointment
    public static void appendLine(String filename, String line) {
        File file = ensureFile(filename);
        
        // peeks at the very last character of the file. 
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            long length = raf.length();
            if (length > 0) {
                raf.seek(length - 1);
                byte lastByte = raf.readByte();
                if (lastByte != '\n' && lastByte != '\r') {
                    raf.writeBytes(System.lineSeparator());
                }
            }
        } catch (IOException e) {
            System.err.println("Error checking file ending: " + e.getMessage());
        }

        // appends the new line
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error appending to " + filename + ": " + e.getMessage());
        }
    }
}