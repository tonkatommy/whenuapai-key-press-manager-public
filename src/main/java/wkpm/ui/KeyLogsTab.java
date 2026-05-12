package wkpm.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import wkpm.service.KeyService;

public class KeyLogsTab extends BorderPane {

    private final KeyService       keyService;
    private final ListView<String> logView = new ListView<>();

    public KeyLogsTab(KeyService keyService) {
        this.keyService = keyService;
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refresh());
        HBox toolbar = new HBox(8, refreshBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(8));
        setTop(toolbar);
        setCenter(logView);
        refresh();
    }

    public void refresh() {
        logView.getItems().setAll(keyService.getAllKeyLogs());
    }
}
