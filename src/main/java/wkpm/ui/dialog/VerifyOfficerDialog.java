package wkpm.ui.dialog;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import wkpm.model.Officer;
import wkpm.service.OfficerService;
import wkpm.util.CardScanParser;

import java.util.Optional;

public class VerifyOfficerDialog extends Stage {

    private Officer selectedOfficer;

    public VerifyOfficerDialog(OfficerService officerService) {
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Verify Officer");

        TextField scanField = new TextField();
        scanField.setPromptText("Scan officer card or type service number...");

        ListView<Officer> officerList = new ListView<>();
        officerList.getItems().addAll(officerService.getAllOfficers());
        officerList.setPrefHeight(180);
        officerList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Officer o, boolean empty) {
                super.updateItem(o, empty);
                setText(empty || o == null ? null
                        : o.getBasicDetails() + "  (" + o.getServiceNo() + ")");
            }
        });

        Button verifyBtn = new Button("Verify");
        Button cancelBtn = new Button("Cancel");
        verifyBtn.setDefaultButton(true);

        Runnable doVerify = () -> {
            String input = scanField.getText().trim();
            if (!input.isEmpty()) {
                String svcNo = CardScanParser.convertToServiceNo(input);
                Optional<Officer> found = officerService.findByServiceNo(svcNo);
                if (found.isEmpty() && svcNo.length() > 1)
                    found = officerService.findByServiceNo(svcNo.substring(0, svcNo.length() - 1));
                if (found.isPresent()) { selectedOfficer = found.get(); close(); return; }
                new Alert(Alert.AlertType.WARNING, "Officer not found: " + input).showAndWait();
                return;
            }
            Officer pick = officerList.getSelectionModel().getSelectedItem();
            if (pick != null) { selectedOfficer = pick; close(); }
            else new Alert(Alert.AlertType.WARNING, "Scan a card or select an officer.").showAndWait();
        };

        verifyBtn.setOnAction(e -> doVerify.run());
        cancelBtn.setOnAction(e -> close());
        scanField.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ENTER) doVerify.run(); });

        HBox btnBar = new HBox(10, verifyBtn, cancelBtn);
        btnBar.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(10,
                new Label("Scan card or select officer from list:"),
                scanField, new Label("— or —"), officerList, btnBar);
        root.setPadding(new Insets(15));
        setScene(new Scene(root, 400, 360));
    }

    public Optional<Officer> getSelectedOfficer() {
        return Optional.ofNullable(selectedOfficer);
    }
}
