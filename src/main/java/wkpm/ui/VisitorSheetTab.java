package wkpm.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import wkpm.model.Visitor;
import wkpm.service.VisitorService;
import wkpm.ui.dialog.VisitorDialog;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.function.Function;

public class VisitorSheetTab extends BorderPane {

    private static final SimpleDateFormat FMT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private final VisitorService     visitorService;
    private final TableView<Visitor> currentTable = buildTable();
    private final TableView<Visitor> logTable     = buildTable();

    public VisitorSheetTab(VisitorService visitorService) {
        this.visitorService = visitorService;
        currentTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        Button signInBtn  = new Button("Sign In Visitor");
        Button signOutBtn = new Button("Sign Out Selected");
        Button refreshBtn = new Button("Refresh");
        signInBtn.setOnAction(e  -> doSignIn());
        signOutBtn.setOnAction(e -> doSignOut());
        refreshBtn.setOnAction(e -> refresh());

        HBox toolbar = new HBox(8, signInBtn, signOutBtn, refreshBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(8));

        VBox.setVgrow(currentTable, Priority.ALWAYS);
        VBox.setVgrow(logTable, Priority.ALWAYS);
        VBox topBox = new VBox(4, new Label("Current Visitors (signed in):"), currentTable);
        VBox botBox = new VBox(4, new Label("Visitor Log (signed out):"), logTable);

        SplitPane split = new SplitPane(topBox, botBox);
        split.setOrientation(Orientation.VERTICAL);
        split.setDividerPositions(0.45);

        setTop(toolbar);
        setCenter(split);
        refresh();
    }

    @SuppressWarnings("unchecked")
    private static TableView<Visitor> buildTable() {
        TableView<Visitor> t = new TableView<>();
        t.getColumns().addAll(
            col("Visitor Name",  v -> v.getVName(),        150),
            col("Nationality",   v -> v.getVNationality(), 100),
            col("ID / Pass No",  v -> v.getVPassNo(),      100),
            col("Destination",   v -> v.getDestination(),  140),
            col("Escorted By",   v -> v.getEscortingName(), 120),
            col("Time In",       v -> v.getTimeIn()  != null ? FMT.format(v.getTimeIn())  : "", 130),
            col("Time Out",      v -> v.getTimeOut() != null ? FMT.format(v.getTimeOut()) : "", 130)
        );
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return t;
    }

    private static TableColumn<Visitor, String> col(String title,
            Function<Visitor, String> getter, double width) {
        TableColumn<Visitor, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> {
            String val = d.getValue() != null ? getter.apply(d.getValue()) : "";
            return new SimpleStringProperty(val != null ? val : "");
        });
        c.setPrefWidth(width);
        return c;
    }

    private void refresh() {
        currentTable.getItems().setAll(visitorService.getCurrentVisitors());
        logTable.getItems().setAll(visitorService.getVisitorLogs());
    }

    private void doSignIn() {
        VisitorDialog dlg = new VisitorDialog();
        dlg.showAndWait();
        if (!dlg.isSaved()) return;
        visitorService.signIn(dlg.buildVisitor());
        refresh();
    }

    private void doSignOut() {
        List<Visitor> sel = List.copyOf(currentTable.getSelectionModel().getSelectedItems());
        if (sel.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Select one or more visitors to sign out.").showAndWait();
            return;
        }
        visitorService.signOut(sel);
        refresh();
    }
}
