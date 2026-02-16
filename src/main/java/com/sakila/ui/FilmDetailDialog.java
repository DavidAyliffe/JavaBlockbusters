package com.sakila.ui;

import com.sakila.db.FilmDao;
import com.sakila.model.Film;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLIntegrityConstraintViolationException;

public class FilmDetailDialog extends Dialog<Void> {

    public FilmDetailDialog(Film film) {
        setTitle(film.getTitle());
        setHeaderText(null);
        setResizable(true);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.setPrefWidth(550);

        int row = 0;
        row = addField(grid, row, "Title", film.getTitle());
        row = addField(grid, row, "Description", film.getDescription());
        row = addField(grid, row, "Release Year", String.valueOf(film.getReleaseYear()));
        row = addField(grid, row, "Language", film.getLanguage());
        row = addField(grid, row, "Rating", film.getRating());
        row = addField(grid, row, "Length", film.getLength() + " min");
        row = addField(grid, row, "Rental Duration", film.getRentalDuration() + " days");
        row = addField(grid, row, "Rental Rate", "$" + film.getRentalRate());
        row = addField(grid, row, "Replacement Cost", "$" + film.getReplacementCost());
        row = addField(grid, row, "Special Features", film.getSpecialFeatures());
        row = addField(grid, row, "Categories", String.join(", ", film.getCategories()));
        addField(grid, row, "Actors", String.join(", ", film.getActors()));

        HBox buttons = new HBox(10);
        buttons.setPadding(new Insets(15, 0, 0, 0));

        Button editBtn = new Button("Edit");
        editBtn.setStyle("-fx-background-color: #2196f3; -fx-text-fill: white;");
        editBtn.setOnAction(e -> {
            close();
            FilmFormDialog form = new FilmFormDialog(film);
            form.showAndWait().ifPresent(updated -> {
                try {
                    FilmDao.update(updated);
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Failed to update: " + ex.getMessage()).showAndWait();
                }
            });
        });

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        deleteBtn.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete \"" + film.getTitle() + "\"?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(bt -> {
                if (bt == ButtonType.YES) {
                    try {
                        FilmDao.delete(film.getFilmId());
                        close();
                    } catch (SQLIntegrityConstraintViolationException ex) {
                        new Alert(Alert.AlertType.WARNING,
                                "Cannot delete this film because it has associated rentals or inventory records. "
                                        + "Remove those first.").showAndWait();
                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR, "Delete failed: " + ex.getMessage()).showAndWait();
                    }
                }
            });
        });

        buttons.getChildren().addAll(editBtn, deleteBtn);

        VBox content = new VBox(grid, buttons);
        getDialogPane().setContent(content);
        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
    }

    private int addField(GridPane grid, int row, String label, String value) {
        Label lbl = new Label(label + ":");
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #555;");
        Label val = new Label(value != null ? value : "N/A");
        val.setWrapText(true);
        val.setMaxWidth(400);
        grid.add(lbl, 0, row);
        grid.add(val, 1, row);
        return row + 1;
    }
}
