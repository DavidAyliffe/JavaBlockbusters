package com.sakila.ui;

import com.sakila.db.FilmDao;
import com.sakila.model.Film;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.math.BigDecimal;
import java.util.List;

public class FilmFormDialog extends Dialog<Film> {

    public FilmFormDialog(Film existing) {
        setTitle(existing == null ? "New Film" : "Edit Film");
        setHeaderText(null);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        TextArea descField = new TextArea();
        descField.setPrefRowCount(3);
        TextField yearField = new TextField();
        ComboBox<String> langCombo = new ComboBox<>();
        TextField durationField = new TextField();
        TextField rateField = new TextField();
        TextField lengthField = new TextField();
        TextField costField = new TextField();
        ComboBox<String> ratingCombo = new ComboBox<>();
        ratingCombo.getItems().addAll("G", "PG", "PG-13", "R", "NC-17");
        TextField featuresField = new TextField();

        try {
            List<String[]> langs = FilmDao.getLanguages();
            for (String[] l : langs) langCombo.getItems().add(l[0] + " - " + l[1]);
        } catch (Exception ex) {
            langCombo.getItems().add("1 - English");
        }

        if (existing != null) {
            titleField.setText(existing.getTitle());
            descField.setText(existing.getDescription());
            yearField.setText(String.valueOf(existing.getReleaseYear()));
            langCombo.setValue(existing.getLanguageId() + " - " + existing.getLanguage());
            durationField.setText(String.valueOf(existing.getRentalDuration()));
            rateField.setText(existing.getRentalRate().toPlainString());
            lengthField.setText(String.valueOf(existing.getLength()));
            costField.setText(existing.getReplacementCost().toPlainString());
            ratingCombo.setValue(existing.getRating());
            featuresField.setText(existing.getSpecialFeatures());
        } else {
            yearField.setText("2024");
            durationField.setText("3");
            rateField.setText("4.99");
            lengthField.setText("90");
            costField.setText("19.99");
            if (!langCombo.getItems().isEmpty()) langCombo.getSelectionModel().selectFirst();
            ratingCombo.setValue("PG");
        }

        int row = 0;
        grid.add(new Label("Title:"), 0, row); grid.add(titleField, 1, row++);
        grid.add(new Label("Description:"), 0, row); grid.add(descField, 1, row++);
        grid.add(new Label("Release Year:"), 0, row); grid.add(yearField, 1, row++);
        grid.add(new Label("Language:"), 0, row); grid.add(langCombo, 1, row++);
        grid.add(new Label("Rental Duration:"), 0, row); grid.add(durationField, 1, row++);
        grid.add(new Label("Rental Rate:"), 0, row); grid.add(rateField, 1, row++);
        grid.add(new Label("Length (min):"), 0, row); grid.add(lengthField, 1, row++);
        grid.add(new Label("Replacement Cost:"), 0, row); grid.add(costField, 1, row++);
        grid.add(new Label("Rating:"), 0, row); grid.add(ratingCombo, 1, row++);
        grid.add(new Label("Special Features:"), 0, row); grid.add(featuresField, 1, row);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                Film film = existing != null ? existing : new Film();
                film.setTitle(titleField.getText().trim());
                film.setDescription(descField.getText().trim());
                film.setReleaseYear(Integer.parseInt(yearField.getText().trim()));
                String langVal = langCombo.getValue();
                film.setLanguageId(Integer.parseInt(langVal.split(" - ")[0].trim()));
                film.setRentalDuration(Integer.parseInt(durationField.getText().trim()));
                film.setRentalRate(new BigDecimal(rateField.getText().trim()));
                film.setLength(Integer.parseInt(lengthField.getText().trim()));
                film.setReplacementCost(new BigDecimal(costField.getText().trim()));
                film.setRating(ratingCombo.getValue());
                film.setSpecialFeatures(featuresField.getText().trim());
                return film;
            }
            return null;
        });
    }
}
