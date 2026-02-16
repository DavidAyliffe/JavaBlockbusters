package com.sakila.ui;

import com.sakila.db.StaffDao;
import com.sakila.model.Staff;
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

public class StaffView extends VBox implements MainLayout.Refreshable {

    private final TableView<Staff> table = new TableView<>();

    @SuppressWarnings("unchecked")
    public StaffView() {
        setPadding(new Insets(25));
        setSpacing(15);

        Label heading = new Label("Staff");
        heading.setFont(Font.font(24));
        heading.setStyle("-fx-font-weight: bold;");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Button addBtn = new Button("Add Staff");
        addBtn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-background-radius: 5;");
        addBtn.setOnAction(e -> {
            StaffFormDialog dlg = new StaffFormDialog();
            dlg.showAndWait().ifPresent(staff -> {
                try {
                    StaffDao.insert(staff);
                    refresh();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Failed to add staff: " + ex.getMessage()).showAndWait();
                }
            });
        });

        Button removeBtn = new Button("Remove");
        removeBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-background-radius: 5;");
        removeBtn.setOnAction(e -> {
            Staff sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Remove " + sel.getFullName() + "?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(bt -> {
                if (bt == ButtonType.YES) {
                    try {
                        StaffDao.delete(sel.getStaffId());
                        refresh();
                    } catch (SQLIntegrityConstraintViolationException ex) {
                        new Alert(Alert.AlertType.WARNING,
                                "Cannot remove this staff member because they have associated rental or payment records.")
                                .showAndWait();
                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR, "Failed to remove: " + ex.getMessage()).showAndWait();
                    }
                }
            });
        });

        toolbar.getChildren().addAll(addBtn, removeBtn);

        TableColumn<Staff, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getStaffId()));
        idCol.setPrefWidth(50);

        TableColumn<Staff, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getFullName()));
        nameCol.setPrefWidth(150);

        TableColumn<Staff, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getEmail()));
        emailCol.setPrefWidth(200);

        TableColumn<Staff, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getUsername()));
        usernameCol.setPrefWidth(100);

        TableColumn<Staff, Number> storeCol = new TableColumn<>("Store");
        storeCol.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getStoreId()));
        storeCol.setPrefWidth(50);

        TableColumn<Staff, String> cityCol = new TableColumn<>("City");
        cityCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getCity()));
        cityCol.setPrefWidth(120);

        TableColumn<Staff, Boolean> activeCol = new TableColumn<>("Active");
        activeCol.setCellValueFactory(cd -> new SimpleBooleanProperty(cd.getValue().isActive()));
        activeCol.setPrefWidth(60);

        table.getColumns().addAll(idCol, nameCol, emailCol, usernameCol, storeCol, cityCol, activeCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(heading, toolbar, table);
    }

    @Override
    public void refresh() {
        javafx.concurrent.Task<List<Staff>> task = new javafx.concurrent.Task<>() {
            @Override
            protected List<Staff> call() throws Exception {
                return StaffDao.findAll();
            }
        };
        task.setOnSucceeded(e -> Platform.runLater(() -> {
            table.getItems().setAll(task.getValue());
        }));
        task.setOnFailed(e -> Platform.runLater(() ->
                new Alert(Alert.AlertType.ERROR, "Failed to load staff: " + task.getException().getMessage())
                        .showAndWait()));
        new Thread(task).start();
    }

    @Override
    public Node getNode() { return this; }
}
