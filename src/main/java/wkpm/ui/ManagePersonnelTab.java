package wkpm.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import wkpm.model.Officer;
import wkpm.model.Person;
import wkpm.repository.PersonRepository;
import wkpm.service.OfficerService;
import wkpm.ui.dialog.EditPersonDialog;

import java.sql.SQLException;
import java.util.List;

public class ManagePersonnelTab extends BorderPane {

    private final PersonRepository   personRepo;
    private final OfficerService     officerService;
    private final TableView<Person>  personTable  = new TableView<>();
    private final TableView<Officer> officerTable = new TableView<>();
    private boolean showingOfficers = false;

    @SuppressWarnings("unchecked")
    public ManagePersonnelTab(PersonRepository personRepo, OfficerService officerService) {
        this.personRepo    = personRepo;
        this.officerService = officerService;

        // Personnel table columns
        TableColumn<Person, String> pSvc   = new TableColumn<>("Service No");
        pSvc.setCellValueFactory(new PropertyValueFactory<>("serviceNo")); pSvc.setPrefWidth(100);
        TableColumn<Person, String> pRank  = new TableColumn<>("Rank");
        pRank.setCellValueFactory(new PropertyValueFactory<>("rank")); pRank.setPrefWidth(70);
        TableColumn<Person, String> pLast  = new TableColumn<>("Last Name");
        pLast.setCellValueFactory(new PropertyValueFactory<>("lastName")); pLast.setPrefWidth(150);
        TableColumn<Person, String> pFirst = new TableColumn<>("First Name");
        pFirst.setCellValueFactory(new PropertyValueFactory<>("firstName")); pFirst.setPrefWidth(130);
        TableColumn<Person, String> pKeys  = new TableColumn<>("Auth Keys");
        pKeys.setCellValueFactory(c -> new SimpleStringProperty(
                String.join(", ", c.getValue().getKeyAuth())));
        pKeys.setPrefWidth(220);
        personTable.getColumns().addAll(pSvc, pRank, pLast, pFirst, pKeys);
        personTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Officers table columns
        TableColumn<Officer, String> oSvc   = new TableColumn<>("Service No");
        oSvc.setCellValueFactory(new PropertyValueFactory<>("serviceNo")); oSvc.setPrefWidth(100);
        TableColumn<Officer, String> oRank  = new TableColumn<>("Rank");
        oRank.setCellValueFactory(new PropertyValueFactory<>("rank")); oRank.setPrefWidth(70);
        TableColumn<Officer, String> oLast  = new TableColumn<>("Last Name");
        oLast.setCellValueFactory(new PropertyValueFactory<>("lastName")); oLast.setPrefWidth(150);
        TableColumn<Officer, String> oFirst = new TableColumn<>("First Name");
        oFirst.setCellValueFactory(new PropertyValueFactory<>("firstName")); oFirst.setPrefWidth(150);
        officerTable.getColumns().addAll(oSvc, oRank, oLast, oFirst);
        officerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Toggle buttons
        ToggleGroup group       = new ToggleGroup();
        ToggleButton personnelBtn = new ToggleButton("View Personnel");
        ToggleButton officersBtn  = new ToggleButton("View Officers");
        personnelBtn.setToggleGroup(group);
        officersBtn.setToggleGroup(group);
        personnelBtn.setSelected(true);
        personnelBtn.setOnAction(e -> { showingOfficers = false; setCenter(personTable);  refresh(); });
        officersBtn.setOnAction(e  -> { showingOfficers = true;  setCenter(officerTable); refresh(); });

        Button addBtn     = new Button("Add");
        Button editBtn    = new Button("Edit");
        Button deleteBtn  = new Button("Delete");
        Button refreshBtn = new Button("Refresh");
        addBtn.setOnAction(e     -> doAdd());
        editBtn.setOnAction(e    -> doEdit());
        deleteBtn.setOnAction(e  -> doDelete());
        refreshBtn.setOnAction(e -> refresh());

        HBox toolbar = new HBox(8, personnelBtn, officersBtn,
                new Separator(), addBtn, editBtn, deleteBtn, refreshBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(8));
        setTop(toolbar);
        setCenter(personTable);
        refresh();
    }

    public void refresh() {
        if (showingOfficers) {
            officerTable.getItems().setAll(officerService.getAllOfficers());
        } else {
            try {
                List<Person> people = personRepo.findAll();
                personTable.getItems().setAll(people);
            } catch (SQLException e) {
                new Alert(Alert.AlertType.ERROR, "Failed to load personnel: " + e.getMessage()).showAndWait();
            }
        }
    }

    private void doAdd() {
        EditPersonDialog dlg = new EditPersonDialog(showingOfficers);
        dlg.showAndWait();
        if (!dlg.isSaved()) return;
        try {
            if (showingOfficers) officerService.save(dlg.buildOfficer());
            else                 personRepo.save(dlg.buildPerson());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Save failed: " + e.getMessage()).showAndWait();
        }
        refresh();
    }

    private void doEdit() {
        if (showingOfficers) {
            Officer sel = officerTable.getSelectionModel().getSelectedItem();
            if (sel == null) { new Alert(Alert.AlertType.WARNING, "Select an officer to edit.").showAndWait(); return; }
            EditPersonDialog dlg = new EditPersonDialog(true, null, sel);
            dlg.showAndWait();
            if (!dlg.isSaved()) return;
            officerService.save(dlg.buildOfficer());
        } else {
            Person sel = personTable.getSelectionModel().getSelectedItem();
            if (sel == null) { new Alert(Alert.AlertType.WARNING, "Select a person to edit.").showAndWait(); return; }
            EditPersonDialog dlg = new EditPersonDialog(false, sel);
            dlg.showAndWait();
            if (!dlg.isSaved()) return;
            try { personRepo.save(dlg.buildPerson()); }
            catch (SQLException e) { new Alert(Alert.AlertType.ERROR, "Save failed: " + e.getMessage()).showAndWait(); }
        }
        refresh();
    }

    private void doDelete() {
        if (showingOfficers) {
            Officer sel = officerTable.getSelectionModel().getSelectedItem();
            if (sel == null) { new Alert(Alert.AlertType.WARNING, "Select an officer to delete.").showAndWait(); return; }
            new Alert(Alert.AlertType.CONFIRMATION, "Delete " + sel.getBasicDetails() + "?",
                    ButtonType.YES, ButtonType.NO)
                .showAndWait()
                .filter(b -> b == ButtonType.YES)
                .ifPresent(b -> { officerService.delete(sel.getServiceNo()); refresh(); });
        } else {
            Person sel = personTable.getSelectionModel().getSelectedItem();
            if (sel == null) { new Alert(Alert.AlertType.WARNING, "Select a person to delete.").showAndWait(); return; }
            new Alert(Alert.AlertType.CONFIRMATION, "Delete " + sel.getBasicDetails() + "?",
                    ButtonType.YES, ButtonType.NO)
                .showAndWait()
                .filter(b -> b == ButtonType.YES)
                .ifPresent(b -> {
                    try { personRepo.delete(sel.getServiceNo()); }
                    catch (SQLException e) {
                        new Alert(Alert.AlertType.ERROR, "Delete failed: " + e.getMessage()).showAndWait();
                    }
                    refresh();
                });
        }
    }
}
