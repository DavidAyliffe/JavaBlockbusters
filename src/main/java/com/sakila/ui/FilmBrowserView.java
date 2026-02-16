package com.sakila.ui;

import com.sakila.db.FilmDao;
import com.sakila.model.Film;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.List;

public class FilmBrowserView extends VBox implements MainLayout.Refreshable {

    private final FlowPane grid = new FlowPane(15, 15);
    private final TextField searchField = new TextField();
    private List<Film> allFilms = new ArrayList<>();

    public FilmBrowserView() {
        setPadding(new Insets(25));
        setSpacing(15);

        Label heading = new Label("Film Browser");
        heading.setFont(Font.font(24));
        heading.setStyle("-fx-font-weight: bold;");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        searchField.setPromptText("Search films...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener((obs, o, n) -> filterFilms(n));

        Button newBtn = new Button("New Film");
        newBtn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-background-radius: 5;");
        newBtn.setOnAction(e -> {
            FilmFormDialog dlg = new FilmFormDialog(null);
            dlg.showAndWait().ifPresent(film -> {
                try {
                    FilmDao.insert(film);
                    refresh();
                } catch (Exception ex) {
                    showError("Failed to create film: " + ex.getMessage());
                }
            });
        });
        toolbar.getChildren().addAll(searchField, newBtn);

        grid.setPadding(new Insets(5));
        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(heading, toolbar, scroll);
    }

    @Override
    public void refresh() {
        javafx.concurrent.Task<List<Film>> task = new javafx.concurrent.Task<>() {
            @Override
            protected List<Film> call() throws Exception {
                return FilmDao.findAll();
            }
        };
        task.setOnSucceeded(e -> Platform.runLater(() -> {
            allFilms = task.getValue();
            filterFilms(searchField.getText());
        }));
        task.setOnFailed(e -> Platform.runLater(() ->
                showError("Failed to load films: " + task.getException().getMessage())));
        new Thread(task).start();
    }

    private void filterFilms(String query) {
        grid.getChildren().clear();
        String q = query == null ? "" : query.toLowerCase();
        allFilms.stream()
                .filter(f -> f.getTitle().toLowerCase().contains(q))
                .forEach(f -> grid.getChildren().add(createCard(f)));
    }

    private Node createCard(Film film) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 6, 0, 0, 2); -fx-cursor: hand;");
        card.setPrefWidth(170);

        int hash = film.getTitle().hashCode();
        double hue = Math.abs(hash % 360);
        Color color = Color.hsb(hue, 0.5, 0.85);
        Rectangle thumb = new Rectangle(150, 200);
        thumb.setFill(color);
        thumb.setArcWidth(8);
        thumb.setArcHeight(8);

        Label title = new Label(film.getTitle());
        title.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        title.setWrapText(true);
        title.setMaxWidth(150);
        title.setAlignment(Pos.CENTER);

        Label rating = new Label(film.getRating() != null ? film.getRating() : "");
        rating.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");

        card.getChildren().addAll(thumb, title, rating);
        card.setOnMouseClicked(e -> openDetail(film.getFilmId()));
        return card;
    }

    private void openDetail(int filmId) {
        try {
            Film full = FilmDao.findById(filmId);
            if (full == null) return;
            FilmDetailDialog dlg = new FilmDetailDialog(full);
            dlg.showAndWait();
            refresh();
        } catch (Exception ex) {
            showError("Failed to load film details: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }

    @Override
    public Node getNode() { return this; }
}
