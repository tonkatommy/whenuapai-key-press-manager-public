package wkpm.ui.dialog;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import wkpm.model.Visitor;

public class VisitorDialog extends Stage {

    private boolean saved = false;
    private final TextField vNameField   = new TextField();
    private final TextField vDobField    = new TextField();
    private final TextField vNatField    = new TextField();
    private final TextField vIdTypeField = new TextField();
    private final TextField vPassNoField = new TextField();
    private final TextField vRegoField   = new TextField();
    private final TextField escSvcField  = new TextField();
    private final TextField escNameField = new TextField();
    private final TextField contactField = new TextField();
    private final TextField destField    = new TextField();

    public VisitorDialog() {
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Sign In Visitor");
        vDobField.setPromptText("dd/MM/yyyy");
        vRegoField.setPromptText("optional");

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(8);
        form.setPadding(new Insets(10));
        int r = 0;
        form.add(new Label("Visitor Name *:"),  0, r); form.add(vNameField,   1, r++);
        form.add(new Label("Date of Birth:"),    0, r); form.add(vDobField,    1, r++);
        form.add(new Label("Nationality:"),      0, r); form.add(vNatField,    1, r++);
        form.add(new Label("ID Type:"),          0, r); form.add(vIdTypeField, 1, r++);
        form.add(new Label("Passport / ID No:"), 0, r); form.add(vPassNoField, 1, r++);
        form.add(new Label("Vehicle Rego:"),     0, r); form.add(vRegoField,   1, r++);
        form.add(new Label("Escorting Svc No:"), 0, r); form.add(escSvcField,  1, r++);
        form.add(new Label("Escorting Name:"),   0, r); form.add(escNameField, 1, r++);
        form.add(new Label("Contact No:"),       0, r); form.add(contactField, 1, r++);
        form.add(new Label("Destination:"),      0, r); form.add(destField,    1, r);

        Button signInBtn = new Button("Sign In");
        Button cancelBtn = new Button("Cancel");
        signInBtn.setDefaultButton(true);
        signInBtn.setOnAction(e -> {
            if (vNameField.getText().trim().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Visitor name is required.").showAndWait();
                return;
            }
            saved = true; close();
        });
        cancelBtn.setOnAction(e -> close());

        HBox btnBar = new HBox(10, signInBtn, cancelBtn);
        btnBar.setAlignment(Pos.CENTER_RIGHT);
        VBox root = new VBox(10, form, btnBar);
        root.setPadding(new Insets(15));
        setScene(new Scene(root, 420, 500));
    }

    public boolean isSaved() { return saved; }

    public Visitor buildVisitor() {
        Visitor v = new Visitor();
        v.setVName(vNameField.getText().trim());
        v.setVDob(vDobField.getText().trim());
        v.setVNationality(vNatField.getText().trim());
        v.setVIdType(vIdTypeField.getText().trim());
        v.setVPassNo(vPassNoField.getText().trim());
        v.setVRego(vRegoField.getText().trim());
        v.setEscortingServiceNo(escSvcField.getText().trim());
        v.setEscortingName(escNameField.getText().trim());
        v.setContactNo(contactField.getText().trim());
        v.setDestination(destField.getText().trim());
        return v;
    }
}
