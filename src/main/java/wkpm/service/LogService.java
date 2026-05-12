package wkpm.service;

import wkpm.util.AppConfig;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class LogService {

    private static final SimpleDateFormat TIMESTAMP = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final SimpleDateFormat DATE_ONLY = new SimpleDateFormat("dd.MM.yyyy");
    private final AppConfig config;

    public LogService(AppConfig config) { this.config = config; }

    public void appendMasterLog(String entry) {
        appendLine(config.getMasterLogPath(), entry);
    }

    public void appendKeyLog(String keyId, String entry) {
        appendLine(config.getKeyLogPath(keyId), entry);
    }

    public void appendProgramLog(String entry) {
        String datetime = new SimpleDateFormat("dd.MM.yyyy HH.mm.ss").format(new Date());
        Path logFile = config.getProgramLogPath(datetime.substring(0, 10));
        appendLine(logFile, new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()) + ": " + entry);
    }

    public void appendVisitorLog(String csvLine) {
        appendLine(config.getVisitorLogPath(), csvLine);
    }

    public void writeMasterLogHeader() {
        Path path = config.getMasterLogPath();
        try {
            Files.createDirectories(path.getParent());
            if (!Files.exists(path)) {
                try (BufferedWriter w = Files.newBufferedWriter(path)) {
                    w.write("Whenuapai Key Manager");
                    w.newLine();
                    w.write("Master Key Log");
                    w.newLine();
                    w.write(DATE_ONLY.format(new Date()));
                    w.newLine();
                    w.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Could not write master log header: " + e.getMessage());
        }
    }

    private void appendLine(Path path, String line) {
        try {
            Files.createDirectories(path.getParent());
            try (BufferedWriter w = Files.newBufferedWriter(path,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                w.write(line);
                w.newLine();
            }
        } catch (IOException e) {
            System.err.println("Could not write log entry to " + path + ": " + e.getMessage());
        }
    }
}
