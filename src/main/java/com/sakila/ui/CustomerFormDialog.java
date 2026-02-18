package com.sakila.ui;

import com.sakila.model.Customer;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class CustomerFormDialog extends Dialog<Customer> {

    public CustomerFormDialog() {
        setTitle("Add Customer");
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
        ComboBox<Integer> storeCombo = new ComboBox<>();
        storeCombo.getItems().addAll(1, 2, 3, 4, 5);
        storeCombo.setValue(1);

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
        grid.add(new Label("Store:"), 0, row); grid.add(storeCombo, 1, row);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                Customer c = new Customer();
                c.setFirstName(firstField.getText().trim());
                c.setLastName(lastField.getText().trim());
                c.setEmail(emailField.getText().trim());
                c.setPhone(phoneField.getText().trim());
                c.setAddress(addressField.getText().trim());
                c.setDistrict(districtField.getText().trim());
                c.setCity(cityField.getText().trim());
                c.setCountry(countryField.getText().trim());
                c.setPostalCode(postalField.getText().trim());
                c.setStoreId(storeCombo.getValue());
                c.setActive(true);
                return c;
            }
            return null;
        });
    }
}
