package com.sakila.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class Sidebar extends VBox {

    private Button activeButton;

    public Sidebar(Consumer<String> onNavigate) {
        setPrefWidth(220);
        setMinWidth(220);
        setMaxWidth(220);
        getStyleClass().add("sidebar");
        setStyle("-fx-background-color: #1e1e2e;");
        setPadding(new Insets(20));
        setSpacing(8);

        Label title = new Label("Sakila Manager");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        title.setPadding(new Insets(0, 0, 20, 0));

        Button dashboardBtn = createNavButton("Dashboard");
        Button filmsBtn = createNavButton("Films");
        Button customersBtn = createNavButton("Customers");
        Button staffBtn = createNavButton("Staff");

        dashboardBtn.setOnAction(e -> { setActive(dashboardBtn); onNavigate.accept("dashboard"); });
        filmsBtn.setOnAction(e -> { setActive(filmsBtn); onNavigate.accept("films"); });
        customersBtn.setOnAction(e -> { setActive(customersBtn); onNavigate.accept("customers"); });
        staffBtn.setOnAction(e -> { setActive(staffBtn); onNavigate.accept("staff"); });

        getChildren().addAll(title, dashboardBtn, filmsBtn, customersBtn, staffBtn);

        setActive(dashboardBtn);
        onNavigate.accept("dashboard");
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(10, 15, 10, 15));
        btn.setStyle(inactiveStyle());
        btn.setOnMouseEntered(e -> {
            if (btn != activeButton) btn.setStyle(hoverStyle());
        });
        btn.setOnMouseExited(e -> {
            if (btn != activeButton) btn.setStyle(inactiveStyle());
        });
        return btn;
    }

    private void setActive(Button btn) {
        if (activeButton != null) activeButton.setStyle(inactiveStyle());
        activeButton = btn;
        btn.setStyle(activeStyle());
    }

    private String inactiveStyle() {
        return "-fx-background-color: transparent; -fx-text-fill: #b0b0c0; "
                + "-fx-font-size: 14px; -fx-cursor: hand;";
    }

    private String hoverStyle() {
        return "-fx-background-color: #2e2e3e; -fx-text-fill: white; "
                + "-fx-font-size: 14px; -fx-cursor: hand; -fx-background-radius: 6;";
    }

    private String activeStyle() {
        return "-fx-background-color: #3a3a5c; -fx-text-fill: white; "
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 6;";
    }
}
