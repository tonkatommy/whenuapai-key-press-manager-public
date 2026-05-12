package wkpm.ui.dialog;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import wkpm.model.Key;
import wkpm.service.KeyService;

import java.text.SimpleDateFormat;

public class KeyInfoDialog extends Stage {

    private static final SimpleDateFormat FMT = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public KeyInfoDialog(Key key, KeyService keyService) {
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Key " + key.getKeyId() + " — " + key.getBuildingName());

        GridPane info = new GridPane();
        info.setHgap(10); info.setVgap(6);
        info.setPadding(new Insets(10));
        int row = 0;
        info.add(new Label("Key ID:"),   0, row); info.add(new Label(key.getKeyId()), 1, row++);
        info.add(new Label("Building:"), 0, row); info.add(new Label(key.getBuildingName()), 1, row++);
        info.add(new Label("Status:"),   0, row); info.add(new Label(key.isAvailable() ? "Available" : "ISSUED"), 1, row++);
        if (!key.isAvailable()) {
            info.add(new Label("Issued To:"),   0, row); info.add(new Label(n(key.getIssuedToServiceNo())),  1, row++);
            info.add(new Label("Issued Date:"), 0, row);
            info.add(new Label(key.getIssuedDate() != null ? FMT.format(key.getIssuedDate()) : "-"), 1, row++);
            info.add(new Label("Verified By:"), 0, row); info.add(new Label(n(key.getVerifiedByServiceNo())), 1, row++);
        }
        if (key.getReturnedDate() != null) {
            info.add(new Label("Last Return:"), 0, row);
            info.add(new Label(FMT.format(key.getReturnedDate())), 1, row++);
        }

        ListView<String> logView = new ListView<>();
        logView.getItems().addAll(keyService.getKeyLogs(key.getKeyId()));
        logView.setPrefHeight(200);

        Button closeBtn = new Button("Close");
        closeBtn.setOnAction(e -> close());

        VBox root = new VBox(10,
                new Label("Key Details:"), info,
                new Separator(), new Label("Transaction Log:"), logView, closeBtn);
        root.setPadding(new Insets(15));
        setScene(new Scene(root, 560, 510));
    }

    private static String n(String s) { return s != null ? s : "-"; }
}
