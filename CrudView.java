package com.studentunion.ui;
import com.studentunion.service.CrudService;
import java.util.function.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Table on the left, edit panel on the right. */
class CrudView extends HBox {
    CrudView(CrudService service, String[] columns, String[] fields) {
        super(18);
        TableView<String[]> table = Ui.table(columns);
        VBox panel = new VBox(6);
        panel.getStyleClass().add("card");
        panel.setMinWidth(290);
        int n = fields.length;
        @SuppressWarnings("unchecked") Supplier<String>[] get = new Supplier[n];
        @SuppressWarnings("unchecked") Consumer<String>[] set = new Consumer[n];
        for (int i = 0; i < n; i++) {
            Control input;
            if (fields[i].equals("Status")) {
                ComboBox<String> box = new ComboBox<>();
                box.getItems().addAll("DRAFT", "OPEN", "CLOSED");
                box.setMaxWidth(Double.MAX_VALUE);
                get[i] = () -> box.getValue() == null ? "" : box.getValue();
                set[i] = v -> box.setValue(v.isEmpty() ? null : v);
                input = box;
            } else {
                TextField text = fields[i].equals("Password") ? new PasswordField() : new TextField();
                text.setDisable(fields[i].endsWith("(automatic)"));
                get[i] = () -> text.getText().trim();
                set[i] = text::setText;
                input = text;
            }
            panel.getChildren().addAll(new Label(fields[i]), input);
        }
        Runnable clear = () -> {
            for (Consumer<String> s : set) s.accept("");
            table.getSelectionModel().clearSelection();
        };
        Supplier<String[]> values = () -> {
            String[] v = new String[n];
            for (int i = 0; i < n; i++) v[i] = get[i].get();
            return v;
        };
        table.getSelectionModel().selectedItemProperty().addListener((o, a, row) -> {
            if (row != null) for (int i = 0; i < n; i++) set[i].accept(i < columns.length ? row[i] : "");
        });
        TextField search = new TextField(); search.setPromptText("Search");
        Ui.Action refresh = () -> Ui.fill(table, service.list(search.getText().trim()));
        HBox first = new HBox(8,
            Ui.button("Save", () -> { service.add(values.get()); clear.run(); refresh.run(); Ui.info("Saved."); }),
            Ui.button("Update", () -> { service.update(values.get()); clear.run(); refresh.run(); Ui.info("Updated."); }));
        HBox second = new HBox(8,
            Ui.quiet("Delete", () -> {
                String[] row = table.getSelectionModel().getSelectedItem();
                if (row == null) throw new IllegalArgumentException("Select a record first.");
                if (!Ui.confirm("Delete record " + row[0] + "?")) return;
                service.delete(row[0]); clear.run(); refresh.run(); Ui.info("Deleted."); }),
            Ui.quiet("Clear", clear::run));
        panel.getChildren().addAll(first, second);
        VBox left = new VBox(10, new HBox(8, search, Ui.button("Search", refresh)), table);
        VBox.setVgrow(table, Priority.ALWAYS);
        HBox.setHgrow(left, Priority.ALWAYS);
        getChildren().addAll(left, panel);
        Ui.safely(refresh);
    }
}
