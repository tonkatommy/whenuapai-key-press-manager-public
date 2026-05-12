package wkpm.ui.dialog;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import wkpm.model.Key;
import wkpm.model.Officer;
import wkpm.model.Person;
import wkpm.service.KeyService;
import wkpm.service.OfficerService;
import wkpm.util.SoundPlayer;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class PersonInfoDialog extends Stage {

    private static final SimpleDateFormat EXPIRY_FMT = new SimpleDateFormat("dd/MM/yyyy");
    private static final int BTN_SIZE = 100;

    private final Person        person;
    private final KeyService    keyService;
    private final OfficerService officerService;
    private final SoundPlayer   soundPlayer;
    private final TilePane      keyGrid = new TilePane();

    public PersonInfoDialog(Person person, KeyService keyService,
                            OfficerService officerService, SoundPlayer soundPlayer) {
        this.person         = person;
        this.keyService     = keyService;
        this.officerService = officerService;
        this.soundPlayer    = soundPlayer;

        initModality(Modality.APPLICATION_MODAL);
        setTitle("Personnel: " + person.getBasicDetails());

        GridPane details = new GridPane();
        details.setHgap(12); details.setVgap(5);
        details.setPadding(new Insets(8));
        details.add(new Label("Service No:"), 0, 0);
        details.add(new Label(person.getServiceNo()), 1, 0);
        details.add(new Label("Rank:"), 0, 1);
        details.add(new Label(person.getRank()), 1, 1);
        details.add(new Label("Name:"), 0, 2);
        details.add(new Label(person.getLastName() + ", " + person.getFirstName()), 1, 2);
        details.add(new Label("Expiry:"), 0, 3);
        details.add(new Label(person.getExpiryDate() != null
                ? EXPIRY_FMT.format(person.getExpiryDate()) : "N/A"), 1, 3);
        details.add(new Label("Auth Keys:"), 0, 4);
        details.add(new Label(String.join(", ", person.getKeyAuth())), 1, 4);

        keyGrid.setPrefTileWidth(BTN_SIZE);
        keyGrid.setPrefTileHeight(BTN_SIZE);
        keyGrid.setHgap(6); keyGrid.setVgap(6);
        keyGrid.setPadding(new Insets(8));
        buildKeyGrid();

        Button issueAllBtn  = new Button("Issue All Available");
        Button returnAllBtn = new Button("Return All Issued");
        issueAllBtn.setOnAction(e  -> doIssueAll());
        returnAllBtn.setOnAction(e -> doReturnAll());

        TextField manualField = new TextField();
        manualField.setPromptText("Enter key number...");
        manualField.setPrefWidth(110);
        Button manIssueBtn  = new Button("Issue");
        Button manReturnBtn = new Button("Return");
        manIssueBtn.setOnAction(e  -> doManual(manualField.getText().trim(), true));
        manReturnBtn.setOnAction(e -> doManual(manualField.getText().trim(), false));
        manualField.setOnKeyPressed(ke -> {
            if (ke.getCode() == KeyCode.ENTER) doManual(manualField.getText().trim(), true);
        });
        HBox manBar = new HBox(6, new Label("Manual:"), manualField, manIssueBtn, manReturnBtn);
        manBar.setAlignment(Pos.CENTER_LEFT);
        manBar.setPadding(new Insets(0, 8, 0, 8));

        Button closeBtn = new Button("Close");
        closeBtn.setOnAction(e -> close());
        HBox bottomBar = new HBox(10, issueAllBtn, returnAllBtn, closeBtn);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(10));

        ScrollPane gridScroll = new ScrollPane(keyGrid);
        gridScroll.setFitToWidth(true);
        gridScroll.setPrefHeight(260);

        VBox root = new VBox(8,
                new Label("Personnel Details:"), details,
                new Separator(),
                new Label("Authorised Keys — click to issue / return:"),
                gridScroll,
                manBar,
                new Separator(),
                bottomBar);
        root.setPadding(new Insets(12));
        setScene(new Scene(root, 640, 620));
    }

    private void buildKeyGrid() {
        keyGrid.getChildren().clear();
        Map<String, Key> keyMap = keyService.getAllKeys().stream()
                .collect(Collectors.toMap(k -> k.getKeyId().toUpperCase(), k -> k));
        for (String authId : person.getKeyAuth()) {
            Key key   = keyMap.get(authId.toUpperCase());
            boolean avail = key == null || key.isAvailable();
            Button btn = new Button(authId + "\n" + (key != null ? key.getBuildingName() : "?"));
            btn.setPrefSize(BTN_SIZE, BTN_SIZE);
            btn.setWrapText(true);
            btn.setAlignment(Pos.CENTER);
            btn.setStyle(avail
                    ? "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;"
                    : "-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-weight: bold;");
            if (key != null) { final Key k = key; btn.setOnAction(e -> doTransaction(k)); }
            keyGrid.getChildren().add(btn);
        }
    }

    private void doTransaction(Key key) {
        VerifyOfficerDialog vd = new VerifyOfficerDialog(officerService);
        vd.showAndWait();
        Optional<Officer> off = vd.getSelectedOfficer();
        if (off.isEmpty()) return;

        String action = key.isAvailable() ? "ISSUE" : "RETURN";
        String msg = String.format("Confirm %s%nKey:    %s — %s%nPerson: %s%nOfficer: %s",
                action, key.getKeyId(), key.getBuildingName(),
                person.getBasicDetails(), off.get().getBasicDetails());
        ConfirmDialog cd = new ConfirmDialog(msg);
        cd.showAndWait();
        if (!cd.isConfirmed()) return;

        try {
            if (key.isAvailable()) keyService.issueKey(key, person, off.get());
            else                   keyService.returnKey(key, person, off.get());
            soundPlayer.playSuccess();
        } catch (RuntimeException ex) {
            soundPlayer.playError();
            new Alert(Alert.AlertType.ERROR, "Transaction failed: " + ex.getMessage()).showAndWait();
        }
        buildKeyGrid();
    }

    private void doIssueAll() {
        List<Key> avail = keyService.getAllKeys().stream()
                .filter(k -> person.getKeyAuth().stream()
                        .anyMatch(a -> a.equalsIgnoreCase(k.getKeyId())) && k.isAvailable())
                .collect(Collectors.toList());
        if (avail.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "No authorised keys available to issue.").showAndWait();
            return;
        }
        VerifyOfficerDialog vd = new VerifyOfficerDialog(officerService);
        vd.showAndWait();
        Optional<Officer> off = vd.getSelectedOfficer();
        if (off.isEmpty()) return;
        String keyList = avail.stream().map(Key::getKeyId).collect(Collectors.joining(", "));
        ConfirmDialog cd = new ConfirmDialog(String.format(
                "Confirm ISSUE ALL%nKeys:   %s%nPerson: %s%nOfficer: %s",
                keyList, person.getBasicDetails(), off.get().getBasicDetails()));
        cd.showAndWait();
        if (!cd.isConfirmed()) return;
        try {
            keyService.issueKeys(avail, person, off.get());
            soundPlayer.playSuccess();
        } catch (RuntimeException ex) {
            soundPlayer.playError();
            new Alert(Alert.AlertType.ERROR, "Issue failed: " + ex.getMessage()).showAndWait();
        }
        buildKeyGrid();
    }

    private void doReturnAll() {
        List<Key> issued = keyService.getAllKeys().stream()
                .filter(k -> person.getKeyAuth().stream()
                        .anyMatch(a -> a.equalsIgnoreCase(k.getKeyId()))
                        && !k.isAvailable()
                        && person.getServiceNo().equals(k.getIssuedToServiceNo()))
                .collect(Collectors.toList());
        if (issued.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                    "No authorised keys currently issued to this person.").showAndWait();
            return;
        }
        VerifyOfficerDialog vd = new VerifyOfficerDialog(officerService);
        vd.showAndWait();
        Optional<Officer> off = vd.getSelectedOfficer();
        if (off.isEmpty()) return;
        String keyList = issued.stream().map(Key::getKeyId).collect(Collectors.joining(", "));
        ConfirmDialog cd = new ConfirmDialog(String.format(
                "Confirm RETURN ALL%nKeys:   %s%nPerson: %s%nOfficer: %s",
                keyList, person.getBasicDetails(), off.get().getBasicDetails()));
        cd.showAndWait();
        if (!cd.isConfirmed()) return;
        try {
            keyService.returnKeys(issued, person, off.get());
            soundPlayer.playSuccess();
        } catch (RuntimeException ex) {
            soundPlayer.playError();
            new Alert(Alert.AlertType.ERROR, "Return failed: " + ex.getMessage()).showAndWait();
        }
        buildKeyGrid();
    }

    private void doManual(String keyId, boolean issue) {
        if (keyId.isEmpty()) return;
        Optional<Key> keyOpt = keyService.getKeyById(keyId.toUpperCase());
        if (keyOpt.isEmpty()) {
            soundPlayer.playError();
            new Alert(Alert.AlertType.WARNING, "Key not found: " + keyId).showAndWait();
            return;
        }
        Key key = keyOpt.get();
        if (issue && !key.isAvailable()) {
            new Alert(Alert.AlertType.WARNING, "Key " + keyId + " is already issued.").showAndWait();
            return;
        }
        if (!issue && key.isAvailable()) {
            new Alert(Alert.AlertType.WARNING, "Key " + keyId + " is not currently issued.").showAndWait();
            return;
        }
        doTransaction(key);
    }
}
