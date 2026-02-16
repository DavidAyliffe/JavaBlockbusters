package com.sakila.ui;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

import java.util.HashMap;
import java.util.Map;

public class MainLayout extends HBox {

    private final StackPane contentArea = new StackPane();
    private final Map<String, Refreshable> views = new HashMap<>();

    public interface Refreshable {
        void refresh();
        javafx.scene.Node getNode();
    }

    public MainLayout() {
        contentArea.setStyle("-fx-background-color: #f4f4f8;");
        HBox.setHgrow(contentArea, Priority.ALWAYS);

        Sidebar sidebar = new Sidebar(this::navigate);
        getChildren().addAll(sidebar, contentArea);
    }

    private void navigate(String viewName) {
        Refreshable view = views.computeIfAbsent(viewName, this::createView);
        contentArea.getChildren().setAll(view.getNode());
        view.refresh();
    }

    private Refreshable createView(String name) {
        return switch (name) {
            case "dashboard" -> new DashboardView();
            case "films" -> new FilmBrowserView();
            case "customers" -> new CustomerView();
            case "staff" -> new StaffView();
            default -> throw new IllegalArgumentException("Unknown view: " + name);
        };
    }
}
