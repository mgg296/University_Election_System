package com.studentunion.data;
import java.io.*;
import java.time.LocalDateTime;

public final class ActivityLog {
    private static final File FILE = new File("data/activity.log");
    private ActivityLog() {}
    public static void write(String message) {
        FILE.getParentFile().mkdirs();
        try (BufferedWriter w = new BufferedWriter(new FileWriter(FILE, true))) {
            w.write(LocalDateTime.now().withNano(0) + "  " + message); w.newLine();
        } catch (IOException e) { System.err.println("Could not write the activity log."); }
    }
    public static String read() throws AppException {
        if (!FILE.exists()) return "No activity yet.";
        StringBuilder out = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new FileReader(FILE))) {
            for (String line; (line = r.readLine()) != null; ) out.append(line).append('\n');
        } catch (IOException e) { throw new AppException("Cannot read the activity log.", e); }
        return out.toString();
    }
}
