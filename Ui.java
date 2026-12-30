package com.studentunion.ui;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.*;

final class Ui {
    interface Action { void run() throws Exception; }
    static void safely(Action a) {
        try { a.run(); }
        catch (com.studentunion.data.AppException | IllegalArgumentException e) { show(Alert.AlertType.ERROR, e.getMessage()); }
        catch (Exception e) { e.printStackTrace(); show(Alert.AlertType.ERROR, "Something went wrong. Please try again."); }
    }
    static void show(Alert.AlertType type, String message) { new Alert(type, message).showAndWait(); }
    static void info(String message) { show(Alert.AlertType.INFORMATION, message); }
    static boolean confirm(String message) {
        return new Alert(Alert.AlertType.CONFIRMATION, message).showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }
    static Button button(String text, Action a) {
        Button b = new Button(text); b.setOnAction(e -> safely(a)); return b;
    }
    static TableView<String[]> table(String... columns) {
        TableView<String[]> t = new TableView<>();
        for (int i = 0; i < columns.length; i++) {
            final int n = i;
            TableColumn<String[], String> c = new TableColumn<>(columns[i]);
            c.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[n]));
            t.getColumns().add(c);
        }
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.setPlaceholder(new Label("Nothing to show yet."));
        return t;
    }
    static void fill(TableView<String[]> t, List<String[]> rows) { t.setItems(FXCollections.observableArrayList(rows)); }
    static Button quiet(String text, Action a) {
        Button b = button(text, a); b.getStyleClass().add("quiet"); return b;
    }
    static Label label(String text, String style) {
        Label l = new Label(text); l.getStyleClass().add(style); return l;
    }
}
