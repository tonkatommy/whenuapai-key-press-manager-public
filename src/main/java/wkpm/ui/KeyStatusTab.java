package wkpm.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import wkpm.model.Key;
import wkpm.model.Person;
import wkpm.service.KeyService;
import wkpm.service.OfficerService;
import wkpm.ui.dialog.KeyInfoDialog;
import wkpm.ui.dialog.PersonInfoDialog;
import wkpm.util.SoundPlayer;

import java.util.ArrayList;
import java.util.List;

public class KeyStatusTab extends BorderPane {

    private static final int PAGE_SIZE   = 24;
    private static final int BUTTON_SIZE = 120;

    private final KeyService     keyService;
    private final OfficerService officerService;
    private final SoundPlayer    soundPlayer;

    private List<Key> allKeys    = new ArrayList<>();
    private int       currentPage = 0;

    private final TilePane  tilePane;
    private final Label     pageLabel;
    private final TextField searchField;

    public KeyStatusTab(KeyService keyService, OfficerService officerService, SoundPlayer soundPlayer) {
        this.keyService     = keyService;
        this.officerService = officerService;
        this.soundPlayer    = soundPlayer;

        searchField = new TextField();
        searchField.setPromptText("Scan card or enter service number / last name, then press Enter…");
        searchField.setPrefHeight(48);
        searchField.setStyle("-fx-font-size: 15px;");
        searchField.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ENTER) doSearch(); });
        HBox searchBar = new HBox(searchField);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchBar.setPadding(new Insets(10));

        tilePane = new TilePane();
        tilePane.setPrefTileWidth(BUTTON_SIZE);
        tilePane.setPrefTileHeight(BUTTON_SIZE);
        tilePane.setHgap(8); tilePane.setVgap(8);
        tilePane.setPadding(new Insets(10));

        Button prevBtn = new Button("◀ Prev");
        Button nextBtn = new Button("Next ▶");
        pageLabel = new Label();
        prevBtn.setOnAction(e -> { if (currentPage > 0) { currentPage--; renderPage(); } });
        nextBtn.setOnAction(e -> {
            if ((currentPage + 1) * PAGE_SIZE < allKeys.size()) { currentPage++; renderPage(); }
        });
        HBox navBar = new HBox(10, prevBtn, pageLabel, nextBtn);
        navBar.setAlignment(Pos.CENTER);
        navBar.setPadding(new Insets(8));

        ScrollPane scroll = new ScrollPane(tilePane);
        scroll.setFitToWidth(true);
        setTop(searchBar);
        setCenter(scroll);
        setBottom(navBar);
        refresh();
    }

    public void refresh() {
        allKeys = keyService.getAllKeys();
        currentPage = 0;
        renderPage();
    }

    private void renderPage() {
        tilePane.getChildren().clear();
        int start      = currentPage * PAGE_SIZE;
        int end        = Math.min(start + PAGE_SIZE, allKeys.size());
        int totalPages = Math.max(1, (int) Math.ceil((double) allKeys.size() / PAGE_SIZE));
        pageLabel.setText(String.format("Page %d / %d  (%d keys total)",
                currentPage + 1, totalPages, allKeys.size()));
        for (int i = start; i < end; i++) {
            Key    key = allKeys.get(i);
            Button btn = new Button(key.getKeyId() + "\n" + key.getBuildingName());
            btn.setPrefSize(BUTTON_SIZE, BUTTON_SIZE);
            btn.setWrapText(true);
            btn.setAlignment(Pos.CENTER);
            btn.setStyle(key.isAvailable()
                    ? "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;"
                    : "-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-weight: bold;");
            final Key k = key;
            btn.setOnAction(e -> openKeyInfo(k));
            tilePane.getChildren().add(btn);
        }
        for (int i = end - start; i < PAGE_SIZE; i++) {
            Button placeholder = new Button();
            placeholder.setPrefSize(BUTTON_SIZE, BUTTON_SIZE);
            placeholder.setDisable(true);
            placeholder.setStyle("-fx-background-color: #E0E0E0;");
            tilePane.getChildren().add(placeholder);
        }
    }

    private void doSearch() {
        String input = searchField.getText().trim();
        if (input.isEmpty()) return;
        List<Person> results = keyService.searchPersonByInput(input);
        if (results.isEmpty()) {
            soundPlayer.playError();
            new Alert(Alert.AlertType.WARNING,
                    "No personnel found matching: " + input).showAndWait();
            searchField.clear();
            return;
        }
        Person person;
        if (results.size() == 1) {
            person = results.get(0);
        } else {
            ChoiceDialog<Person> pick = new ChoiceDialog<>(results.get(0), results);
            pick.setHeaderText("Multiple matches — select person:");
            var choice = pick.showAndWait();
            if (choice.isEmpty()) return;
            person = choice.get();
        }
        new PersonInfoDialog(person, keyService, officerService, soundPlayer).showAndWait();
        searchField.clear();
        refresh();
    }

    private void openKeyInfo(Key key) {
        new KeyInfoDialog(key, keyService).showAndWait();
        refresh();
    }
}
