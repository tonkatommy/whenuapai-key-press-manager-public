package wkpm.util;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class AppConfig {

    private static final String APP_FOLDER = "Whenuapai Key Manager";
    private final Path appDataDir;
    private final Properties config = new Properties();
    private final Properties secrets = new Properties();

    public AppConfig() {
        String appData = System.getenv("APPDATA");
        if (appData == null) appData = System.getProperty("user.home");
        appDataDir = Path.of(appData, APP_FOLDER);
        initDirectories();
        loadOrCreate("config.properties", config);
        loadOrCreate("secrets.properties", secrets);
        initOverrideDirectories();
    }

    private void initDirectories() {
        try {
            Files.createDirectories(appDataDir);
            Files.createDirectories(appDataDir.resolve("Logs/Keys"));
            Files.createDirectories(appDataDir.resolve("Logs/Master"));
            Files.createDirectories(appDataDir.resolve("Logs/Program"));
        } catch (IOException e) {
            throw new RuntimeException("Cannot create app data directories: " + e.getMessage(), e);
        }
    }

    private void initOverrideDirectories() {
        String override = config.getProperty("logs.folder.override", "").trim();
        if (override.isEmpty()) return;
        try {
            Path base = Path.of(override);
            Files.createDirectories(base);
            Files.createDirectories(base.resolve("Keys"));
            Files.createDirectories(base.resolve("Master"));
            Files.createDirectories(base.resolve("Program"));
        } catch (IOException e) {
            throw new RuntimeException("Cannot create override log directories: " + e.getMessage(), e);
        }
    }

    private void loadOrCreate(String filename, Properties props) {
        Path file = appDataDir.resolve(filename);
        if (!Files.exists(file)) {
            try (InputStream example = getClass().getClassLoader()
                    .getResourceAsStream(filename + ".example")) {
                if (example != null) Files.copy(example, file);
            } catch (IOException e) {
                // silently skip — properties will use defaults
            }
        }
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file)) {
                props.load(r);
            } catch (IOException e) {
                // silently skip — use defaults
            }
        }
    }

    public Path getAppDataDir() { return appDataDir; }

    public Path getDbPath() { return appDataDir.resolve("wkpm.db"); }

    private Path resolveLogsSubdir(String subfolder) {
        String override = config.getProperty("logs.folder.override", "").trim();
        if (override.isEmpty()) {
            return subfolder.isEmpty() ? appDataDir.resolve("Logs") : appDataDir.resolve("Logs/" + subfolder);
        } else {
            return subfolder.isEmpty() ? Path.of(override) : Path.of(override, subfolder);
        }
    }

    public Path getMasterLogPath() {
        return resolveLogsSubdir("Master").resolve("Master Key Logs.csv");
    }

    public Path getKeyLogPath(String keyId) {
        return resolveLogsSubdir("Keys").resolve("Key " + keyId + " Logs.csv");
    }

    public Path getProgramLogPath(String datetime) {
        return resolveLogsSubdir("Program").resolve("Program Logs - " + datetime + ".txt");
    }

    public Path getVisitorLogPath() {
        return resolveLogsSubdir("").resolve("Visitor Logs.csv");
    }

    public Path getLogsBaseDir() {
        return resolveLogsSubdir("");
    }

    public int getInactivityTimeoutMinutes() {
        try {
            return Integer.parseInt(config.getProperty("inactivity.timeout.minutes", "1").trim());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    public String getAesDecryptKey() {
        return secrets.getProperty("aes.decrypt.key", "");
    }
}
