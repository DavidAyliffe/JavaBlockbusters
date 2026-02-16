package com.sakila.ui;

import com.sakila.db.CustomerDao;
import com.sakila.model.Customer;
import javafx.application.Platform;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class CustomerView extends VBox implements MainLayout.Refreshable {

    private final TableView<Customer> table = new TableView<>();

    @SuppressWarnings("unchecked")
    public CustomerView() {
        setPadding(new Insets(25));
        setSpacing(15);

        Label heading = new Label("Customers");
        heading.setFont(Font.font(24));
        heading.setStyle("-fx-font-weight: bold;");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Button addBtn = new Button("Add Customer");
        addBtn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-background-radius: 5;");
        addBtn.setOnAction(e -> {
            CustomerFormDialog dlg = new CustomerFormDialog();
            dlg.showAndWait().ifPresent(cust -> {
                try {
                    CustomerDao.insert(cust);
                    refresh();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Failed to add customer: " + ex.getMessage()).showAndWait();
                }
            });
        });

        Button removeBtn = new Button("Remove");
        removeBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-background-radius: 5;");
        removeBtn.setOnAction(e -> {
            Customer sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Remove " + sel.getFullName() + "?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(bt -> {
                if (bt == ButtonType.YES) {
                    try {
                        CustomerDao.delete(sel.getCustomerId());
                        refresh();
                    } catch (SQLIntegrityConstraintViolationException ex) {
                        new Alert(Alert.AlertType.WARNING,
                                "Cannot remove this customer because they have associated rental or payment records.")
                                .showAndWait();
                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR, "Failed to remove: " + ex.getMessage()).showAndWait();
                    }
                }
            });
        });

        toolbar.getChildren().addAll(addBtn, removeBtn);

        TableColumn<Customer, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getCustomerId()));
        idCol.setPrefWidth(50);

        TableColumn<Customer, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getFullName()));
        nameCol.setPrefWidth(150);

        TableColumn<Customer, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getEmail()));
        emailCol.setPrefWidth(200);

        TableColumn<Customer, String> cityCol = new TableColumn<>("City");
        cityCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getCity()));
        cityCol.setPrefWidth(120);

        TableColumn<Customer, String> countryCol = new TableColumn<>("Country");
        countryCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getCountry()));
        countryCol.setPrefWidth(120);

        TableColumn<Customer, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getPhone()));
        phoneCol.setPrefWidth(120);

        TableColumn<Customer, Boolean> activeCol = new TableColumn<>("Active");
        activeCol.setCellValueFactory(cd -> new SimpleBooleanProperty(cd.getValue().isActive()));
        activeCol.setPrefWidth(60);

        TableColumn<Customer, Number> storeCol = new TableColumn<>("Store");
        storeCol.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getStoreId()));
        storeCol.setPrefWidth(50);

        table.getColumns().addAll(idCol, nameCol, emailCol, cityCol, countryCol, phoneCol, activeCol, storeCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(heading, toolbar, table);
    }

    @Override
    public void refresh() {
        javafx.concurrent.Task<List<Customer>> task = new javafx.concurrent.Task<>() {
            @Override
            protected List<Customer> call() throws Exception {
                return CustomerDao.findAll();
            }
        };
        task.setOnSucceeded(e -> Platform.runLater(() -> {
            table.getItems().setAll(task.getValue());
        }));
        task.setOnFailed(e -> Platform.runLater(() ->
                new Alert(Alert.AlertType.ERROR, "Failed to load customers: " + task.getException().getMessage())
                        .showAndWait()));
        new Thread(task).start();
    }

    @Override
    public Node getNode() { return this; }
}
