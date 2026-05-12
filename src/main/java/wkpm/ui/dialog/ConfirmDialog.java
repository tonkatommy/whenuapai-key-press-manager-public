package wkpm.ui.dialog;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ConfirmDialog extends Stage {

    private boolean confirmed = false;

    public ConfirmDialog(String message) {
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Confirm");

        Label msgLabel = new Label(message);
        msgLabel.setWrapText(true);
        msgLabel.setStyle("-fx-font-size: 14px;");

        Button confirmBtn = new Button("Confirm");
        Button cancelBtn  = new Button("Cancel");
        confirmBtn.setDefaultButton(true);
        confirmBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");

        confirmBtn.setOnAction(e -> { confirmed = true; close(); });
        cancelBtn.setOnAction(e -> close());

        HBox btnBar = new HBox(15, confirmBtn, cancelBtn);
        btnBar.setAlignment(Pos.CENTER);

        VBox root = new VBox(20, msgLabel, new Separator(), btnBar);
        root.setPadding(new Insets(20));

        setScene(new Scene(root, 400, 250));
    }

    public boolean isConfirmed() { return confirmed; }
}
