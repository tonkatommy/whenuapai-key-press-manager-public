package wkpm.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import wkpm.service.ImportService;
import wkpm.util.AppConfig;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class SettingsTab extends BorderPane {

    private final ImportService importService;
    private final AppConfig     config;
    private final Runnable      onDataChanged;

    public SettingsTab(ImportService importService, AppConfig config, Runnable onDataChanged) {
        this.importService = importService;
        this.config        = config;
        this.onDataChanged = onDataChanged;

        Button importPersonnelBtn = new Button("Import Personnel  (PersonnelList.csv)");
        Button importKeysBtn      = new Button("Import Key List   (KeyList.csv)");
        Button importUpdateBtn    = new Button("Import Update File (AES-encrypted)");
        Button openLogsBtn        = new Button("Open Logs Folder");

        importPersonnelBtn.setOnAction(e -> doImportPersonnel());
        importKeysBtn.setOnAction(e      -> doImportKeys());
        importUpdateBtn.setOnAction(e    -> doImportUpdate());
        openLogsBtn.setOnAction(e        -> doOpenLogs());

        Label infoLabel = new Label(
                "App data dir:       " + config.getAppDataDir() + "\n" +
                "Inactivity timeout: " + config.getInactivityTimeoutMinutes() + " minute(s)");
        infoLabel.setWrapText(true);

        VBox content = new VBox(14,
                new Label("--- Import ---"),
                importPersonnelBtn, importKeysBtn, importUpdateBtn,
                new Separator(),
                new Label("--- Logs ---"),
                openLogsBtn,
                new Separator(),
                new Label("--- Configuration ---"),
                infoLabel);
        content.setPadding(new Insets(20));
        content.setMaxWidth(520);
        content.setAlignment(Pos.TOP_LEFT);
        setCenter(content);
    }

    private void doImportPersonnel() {
        File f = chooseFile("Import PersonnelList.csv");
        if (f == null) return;
        try {
            showResult("Personnel import complete.", importService.importPersonnel(f));
            onDataChanged.run();
        } catch (IOException e) { new Alert(Alert.AlertType.ERROR, "Import failed: " + e.getMessage()).showAndWait(); }
    }

    private void doImportKeys() {
        File f = chooseFile("Import KeyList.csv");
        if (f == null) return;
        try {
            showResult("Key list import complete.", importService.importKeys(f));
            onDataChanged.run();
        } catch (IOException e) { new Alert(Alert.AlertType.ERROR, "Import failed: " + e.getMessage()).showAndWait(); }
    }

    private void doImportUpdate() {
        File f = chooseFile("Import Update File");
        if (f == null) return;
        try {
            importService.importUpdate(f);
            new Alert(Alert.AlertType.INFORMATION, "Update file applied successfully.").showAndWait();
            onDataChanged.run();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR,
                    "Update failed: " + e.getMessage() +
                    "\nCheck secrets.properties aes.decrypt.key.").showAndWait();
        }
    }

    private void doOpenLogs() {
        try { Desktop.getDesktop().open(config.getLogsBaseDir().toFile()); }
        catch (IOException | UnsupportedOperationException e) {
            new Alert(Alert.AlertType.ERROR, "Cannot open folder: " + config.getLogsBaseDir()).showAndWait();
        }
    }

    private File chooseFile(String title) {
        FileChooser fc = new FileChooser();
        fc.setTitle(title);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        return fc.showOpenDialog(getScene() != null ? getScene().getWindow() : null);
    }

    private void showResult(String header, List<String> skipped) {
        String msg = header + (skipped.isEmpty() ? "" :
                "\n\nSkipped " + skipped.size() + " row(s):\n" + String.join("\n", skipped));
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }
}
