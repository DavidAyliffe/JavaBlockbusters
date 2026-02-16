package com.sakila.ui;

import com.sakila.model.Staff;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class StaffFormDialog extends Dialog<Staff> {

    public StaffFormDialog() {
        setTitle("Add Staff");
        setHeaderText(null);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField firstField = new TextField();
        TextField lastField = new TextField();
        TextField emailField = new TextField();
        TextField phoneField = new TextField();
        TextField addressField = new TextField();
        TextField districtField = new TextField();
        TextField cityField = new TextField();
        TextField countryField = new TextField();
        TextField postalField = new TextField();
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        ComboBox<Integer> storeCombo = new ComboBox<>();
        storeCombo.getItems().addAll(1, 2);
        storeCombo.setValue(1);
        CheckBox activeCheck = new CheckBox("Active");
        activeCheck.setSelected(true);

        int row = 0;
        grid.add(new Label("First Name:"), 0, row); grid.add(firstField, 1, row++);
        grid.add(new Label("Last Name:"), 0, row); grid.add(lastField, 1, row++);
        grid.add(new Label("Email:"), 0, row); grid.add(emailField, 1, row++);
        grid.add(new Label("Phone:"), 0, row); grid.add(phoneField, 1, row++);
        grid.add(new Label("Address:"), 0, row); grid.add(addressField, 1, row++);
        grid.add(new Label("District:"), 0, row); grid.add(districtField, 1, row++);
        grid.add(new Label("City:"), 0, row); grid.add(cityField, 1, row++);
        grid.add(new Label("Country:"), 0, row); grid.add(countryField, 1, row++);
        grid.add(new Label("Postal Code:"), 0, row); grid.add(postalField, 1, row++);
        grid.add(new Label("Username:"), 0, row); grid.add(usernameField, 1, row++);
        grid.add(new Label("Password:"), 0, row); grid.add(passwordField, 1, row++);
        grid.add(new Label("Store:"), 0, row); grid.add(storeCombo, 1, row++);
        grid.add(activeCheck, 1, row);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                Staff s = new Staff();
                s.setFirstName(firstField.getText().trim());
                s.setLastName(lastField.getText().trim());
                s.setEmail(emailField.getText().trim());
                s.setPhone(phoneField.getText().trim());
                s.setAddress(addressField.getText().trim());
                s.setDistrict(districtField.getText().trim());
                s.setCity(cityField.getText().trim());
                s.setCountry(countryField.getText().trim());
                s.setPostalCode(postalField.getText().trim());
                s.setUsername(usernameField.getText().trim());
                s.setPassword(passwordField.getText());
                s.setStoreId(storeCombo.getValue());
                s.setActive(activeCheck.isSelected());
                return s;
            }
            return null;
        });
    }
}
