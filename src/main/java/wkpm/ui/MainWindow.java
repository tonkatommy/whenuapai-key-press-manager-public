package wkpm.ui;

import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import wkpm.repository.*;
import wkpm.service.*;
import wkpm.util.*;

public class MainWindow {

    private final TabPane tabPane;
    private final Stage   stage;

    public MainWindow(Stage stage, AppConfig config) {
        this.stage = stage;

        Database db = new Database(config);

        LogService    logService   = new LogService(config);
        AesDecryptor  aes          = new AesDecryptor(config.getAesDecryptKey());
        SoundPlayer   soundPlayer  = new SoundPlayer();

        PersonRepository  personRepo  = new PersonRepository(db);
        KeyRepository     keyRepo     = new KeyRepository(db);
        OfficerRepository officerRepo = new OfficerRepository(db);
        VisitorRepository visitorRepo = new VisitorRepository(db);

        KeyService     keyService     = new KeyService(keyRepo, personRepo, logService);
        OfficerService officerService = new OfficerService(officerRepo);
        ImportService  importService  = new ImportService(personRepo, officerRepo, keyRepo, aes);
        VisitorService visitorService = new VisitorService(visitorRepo, logService);

        logService.writeMasterLogHeader();

        KeyStatusTab       keyStatusTab    = new KeyStatusTab(keyService, officerService, soundPlayer);
        ManagePersonnelTab personnelTab    = new ManagePersonnelTab(personRepo, officerService);
        ManageKeysTab      manageKeysTab   = new ManageKeysTab(keyService);
        KeyLogsTab         keyLogsTab      = new KeyLogsTab(keyService);

        Runnable refreshAll = () -> {
            keyStatusTab.refresh();
            personnelTab.refresh();
            manageKeysTab.refresh();
            keyLogsTab.refresh();
        };

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getTabs().addAll(
            new Tab("Key Status",        keyStatusTab),
            new Tab("Manage Personnel",  personnelTab),
            new Tab("Key List",          manageKeysTab),
            new Tab("Visitor Sheet",     new VisitorSheetTab(visitorService)),
            new Tab("Key Logs",          keyLogsTab),
            new Tab("Settings / Update", new SettingsTab(importService, config, refreshAll))
        );

        stage.setTitle("Whenuapai Key Press Manager");
        stage.setScene(new Scene(new BorderPane(tabPane), 1100, 700));
    }

    public void show() { stage.show(); }

    public void resetToFirstTab() {
        tabPane.getSelectionModel().select(0);
    }
}
