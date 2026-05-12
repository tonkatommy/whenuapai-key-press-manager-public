package wkpm.ui.dialog;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import wkpm.model.Officer;
import wkpm.model.Person;

public class EditPersonDialog extends Stage {

    private boolean saved = false;
    private final boolean  isOfficer;
    private final TextField serviceNoField = new TextField();
    private final TextField rankField      = new TextField();
    private final TextField lastNameField  = new TextField();
    private final TextField firstNameField = new TextField();
    private final TextArea  keyAuthArea    = new TextArea();

    public EditPersonDialog(boolean isOfficer) {
        this(isOfficer, null, null);
    }

    public EditPersonDialog(boolean isOfficer, Person person) {
        this(isOfficer, person, null);
    }

    public EditPersonDialog(boolean isOfficer, Person person, Officer officer) {
        this.isOfficer = isOfficer;
        initModality(Modality.APPLICATION_MODAL);
        setTitle(isOfficer ? (officer == null ? "Add Officer"    : "Edit Officer")
                           : (person  == null ? "Add Personnel" : "Edit Personnel"));

        keyAuthArea.setPromptText("Comma-separated key IDs, e.g. 1,2,3A");
        keyAuthArea.setPrefRowCount(3);

        if (person != null) {
            serviceNoField.setText(person.getServiceNo());
            rankField.setText(person.getRank());
            lastNameField.setText(person.getLastName());
            firstNameField.setText(person.getFirstName());
            keyAuthArea.setText(String.join(",", person.getKeyAuth()));
        } else if (officer != null) {
            serviceNoField.setText(officer.getServiceNo());
            rankField.setText(officer.getRank());
            lastNameField.setText(officer.getLastName());
            firstNameField.setText(officer.getFirstName());
        }

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(8);
        form.setPadding(new Insets(10));
        int r = 0;
        form.add(new Label("Service No:"), 0, r); form.add(serviceNoField, 1, r++);
        form.add(new Label("Rank:"),       0, r); form.add(rankField,      1, r++);
        form.add(new Label("Last Name:"),  0, r); form.add(lastNameField,  1, r++);
        form.add(new Label("First Name:"), 0, r); form.add(firstNameField, 1, r++);
        if (!isOfficer) {
            form.add(new Label("Auth Keys\n(comma-sep):"), 0, r); form.add(keyAuthArea, 1, r);
        }

        Button saveBtn   = new Button("Save");
        Button cancelBtn = new Button("Cancel");
        saveBtn.setDefaultButton(true);
        saveBtn.setOnAction(e -> {
            if (serviceNoField.getText().trim().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Service number is required.").showAndWait();
                return;
            }
            saved = true; close();
        });
        cancelBtn.setOnAction(e -> close());

        HBox btnBar = new HBox(10, saveBtn, cancelBtn);
        btnBar.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(10, form, btnBar);
        root.setPadding(new Insets(15));
        setScene(new Scene(root, 420, isOfficer ? 300 : 380));
    }

    public boolean isSaved() { return saved; }

    public Person buildPerson() {
        Person p = new Person(serviceNoField.getText().trim(), rankField.getText().trim(),
                lastNameField.getText().trim(), firstNameField.getText().trim());
        String auth = keyAuthArea.getText().trim();
        if (!auth.isEmpty()) {
            for (String k : auth.split(",")) {
                String t = k.trim();
                if (!t.isEmpty()) p.addKeyAuth(t);
            }
            p.sortKeyAuth();
        }
        return p;
    }

    public Officer buildOfficer() {
        return new Officer(serviceNoField.getText().trim(), rankField.getText().trim(),
                lastNameField.getText().trim(), firstNameField.getText().trim());
    }
}
