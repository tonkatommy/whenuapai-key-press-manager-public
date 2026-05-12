package wkpm.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import wkpm.model.Key;
import wkpm.service.KeyService;
import wkpm.ui.dialog.KeyInfoDialog;

import java.text.SimpleDateFormat;

public class ManageKeysTab extends BorderPane {

    private static final SimpleDateFormat FMT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private final KeyService     keyService;
    private final TableView<Key> table = new TableView<>();

    @SuppressWarnings("unchecked")
    public ManageKeysTab(KeyService keyService) {
        this.keyService = keyService;

        TableColumn<Key, String> idCol      = new TableColumn<>("Key ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("keyId")); idCol.setPrefWidth(70);
        TableColumn<Key, String> bldCol     = new TableColumn<>("Building");
        bldCol.setCellValueFactory(new PropertyValueFactory<>("buildingName")); bldCol.setPrefWidth(180);
        TableColumn<Key, String> statusCol  = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isAvailable() ? "Available" : "ISSUED"));
        statusCol.setPrefWidth(80);
        TableColumn<Key, String> issuedToCol = new TableColumn<>("Issued To");
        issuedToCol.setCellValueFactory(new PropertyValueFactory<>("issuedToServiceNo"));
        issuedToCol.setPrefWidth(100);
        TableColumn<Key, String> issuedDtCol = new TableColumn<>("Issued Date");
        issuedDtCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getIssuedDate() != null ? FMT.format(c.getValue().getIssuedDate()) : ""));
        issuedDtCol.setPrefWidth(130);
        TableColumn<Key, String> retByCol   = new TableColumn<>("Returned By");
        retByCol.setCellValueFactory(new PropertyValueFactory<>("returnedByServiceNo"));
        retByCol.setPrefWidth(110);

        table.getColumns().addAll(idCol, bldCol, statusCol, issuedToCol, issuedDtCol, retByCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setRowFactory(tv -> {
            TableRow<Key> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    new KeyInfoDialog(row.getItem(), keyService).showAndWait();
                    refresh();
                }
            });
            return row;
        });

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refresh());
        HBox toolbar = new HBox(8, refreshBtn,
                new Label("Double-click a key to view its transaction log"));
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(8));
        setTop(toolbar);
        setCenter(table);
        refresh();
    }

    public void refresh() {
        table.getItems().setAll(keyService.getAllKeys());
    }
}
