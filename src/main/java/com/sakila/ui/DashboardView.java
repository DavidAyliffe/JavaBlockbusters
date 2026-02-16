package com.sakila.ui;

import com.sakila.db.DashboardDao;
import com.sakila.model.DashboardStats;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

import java.math.BigDecimal;
import java.util.Map;

public class DashboardView extends ScrollPane implements MainLayout.Refreshable {

    private final Label revenueLabel = new Label("$0.00");
    private final Label inventoryLabel = new Label("0");
    private final Label overdueLabel = new Label("0");
    private final VBox chartsBox = new VBox(20);
    private final VBox tablesBox = new VBox(20);

    public DashboardView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(25));

        Label heading = new Label("Dashboard");
        heading.setFont(Font.font(24));
        heading.setStyle("-fx-font-weight: bold;");

        HBox cards = new HBox(20);
        cards.getChildren().addAll(
                summaryCard("Total Revenue", revenueLabel, "#4caf50"),
                summaryCard("Total Inventory", inventoryLabel, "#2196f3"),
                summaryCard("Overdue Rentals", overdueLabel, "#f44336"));

        root.getChildren().addAll(heading, cards, chartsBox, tablesBox);
        setContent(root);
        setFitToWidth(true);
        setStyle("-fx-background-color: #f4f4f8;");
    }

    private VBox summaryCard(String title, Label valueLabel, String color) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPrefWidth(250);

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: #666; -fx-font-size: 13px;");
        valueLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        card.getChildren().addAll(titleLbl, valueLabel);
        return card;
    }

    @Override
    public void refresh() {
        javafx.concurrent.Task<DashboardStats> task = new javafx.concurrent.Task<>() {
            @Override
            protected DashboardStats call() throws Exception {
                return DashboardDao.loadStats();
            }
        };
        task.setOnSucceeded(e -> Platform.runLater(() -> populateStats(task.getValue())));
        task.setOnFailed(e -> Platform.runLater(() -> {
            Throwable ex = task.getException();
            revenueLabel.setText("Error");
            inventoryLabel.setText("Error");
            overdueLabel.setText("Error");
            chartsBox.getChildren().setAll(new Label("Failed to load dashboard: " + ex.getMessage()));
        }));
        new Thread(task).start();
    }

    private void populateStats(DashboardStats stats) {
        revenueLabel.setText(String.format("$%,.2f", stats.getTotalRevenue()));
        inventoryLabel.setText(String.valueOf(stats.getTotalInventory()));
        overdueLabel.setText(String.valueOf(stats.getOverdueRentalCount()));

        chartsBox.getChildren().clear();
        HBox row1 = new HBox(20);
        row1.getChildren().addAll(
                buildBarChart("Revenue by Category", stats.getRevenueByCategory()),
                buildPieChart("Films by Rating", stats.getFilmsByRating()));
        HBox row2 = new HBox(20);
        row2.getChildren().addAll(
                buildBarChartInt("Most Rented Films", stats.getMostRentedFilms()),
                buildBarChart("Revenue by Store", stats.getRevenueByStore()));
        chartsBox.getChildren().addAll(row1, row2);

        tablesBox.getChildren().clear();
        tablesBox.getChildren().addAll(
                buildTable("Top 10 Paying Customers", new String[]{"Name", "Email", "Total Paid"}, stats.getTopPayingCustomers()),
                buildTable("Overdue Rentals", new String[]{"Customer", "Film", "Rental Date"}, stats.getOverdueRentals()),
                buildTable("Stock by Store", new String[]{"Store", "Total Stock", "Rented Out", "Available"}, stats.getStockByStore()));
    }

    private Node buildBarChart(String title, Map<String, BigDecimal> data) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.setPrefSize(450, 300);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        data.forEach((k, v) -> series.getData().add(new XYChart.Data<>(k, v)));
        chart.getData().add(series);
        return chart;
    }

    private Node buildBarChartInt(String title, Map<String, Integer> data) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.setPrefSize(450, 300);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        data.forEach((k, v) -> series.getData().add(new XYChart.Data<>(k, v)));
        chart.getData().add(series);
        return chart;
    }

    private Node buildPieChart(String title, Map<String, Integer> data) {
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        data.forEach((k, v) -> pieData.add(new PieChart.Data(k + " (" + v + ")", v)));
        PieChart chart = new PieChart(pieData);
        chart.setTitle(title);
        chart.setPrefSize(450, 300);
        return chart;
    }

    @SuppressWarnings("unchecked")
    private Node buildTable(String title, String[] columns, java.util.List<String[]> rows) {
        VBox box = new VBox(5);
        Label lbl = new Label(title);
        lbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TableView<String[]> table = new TableView<>();
        table.setPrefHeight(Math.min(50 + rows.size() * 30, 350));
        for (int i = 0; i < columns.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(columns[i]);
            col.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
                    idx < cd.getValue().length ? cd.getValue()[idx] : ""));
            col.setPrefWidth(180);
            table.getColumns().add(col);
        }
        table.getItems().addAll(rows);
        box.getChildren().addAll(lbl, table);
        return box;
    }

    @Override
    public Node getNode() { return this; }
}
