package com.studentunion.ui;
import com.studentunion.data.ActivityLog;
import com.studentunion.model.Person;
import com.studentunion.service.*;
import java.util.*;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

class Shell extends BorderPane {
    private final VoteService votes = new VoteService();
    private final HBox menu = new HBox(4);

    Shell(Person user, Runnable logout) {
        Region gap = new Region(); HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = new HBox(10, Ui.label("WSU Student Union Voting", "app-name"), gap,
                Ui.label(user.getFullName(), "app-user"), Ui.button("Log out", logout::run), Ui.button("Exit", Platform::exit));
        top.getStyleClass().add("topbar");
        menu.getStyleClass().add("nav");
        setTop(new VBox(top, menu));

        Button home = page("Dashboard", () -> dashboard(user));
        if (user.isAdmin()) {
            page("Students", () -> new CrudView(new StudentService(),
                    new String[]{"ID", "Full name", "Department", "Year", "Email"},
                    new String[]{"Student ID", "Full name", "Department", "Year", "Email", "Password"}));
            page("Elections", () -> new CrudView(new ElectionService(),
                    new String[]{"ID", "Title", "Status"},
                    new String[]{"ID (automatic)", "Title", "Status"}));
            page("Candidates", () -> new CrudView(new CandidateService(),
                    new String[]{"ID", "Election ID", "Student ID", "Position", "Name", "Election"},
                    new String[]{"ID (automatic)", "Election ID", "Student ID", "Position"}));
        } else page("Vote", () -> scroll(ballot(user)));
        page("Results", () -> scroll(results(user)));
        if (user.isAdmin()) page("Activity log", () -> {
            TextArea log = new TextArea(); log.setEditable(false);
            Ui.safely(() -> log.setText(ActivityLog.read()));
            return log;
        });
        page("Change password", () -> passwordPage(user));
        home.fire();
    }
    private Button page(String name, Supplier<Node> view) {
        Button b = new Button(name);
        b.getStyleClass().add("tab");
        b.setOnAction(e -> {
            menu.getChildren().forEach(n -> n.getStyleClass().remove("active"));
            b.getStyleClass().add("active");
            Node content = view.get();
            VBox.setVgrow(content, Priority.ALWAYS);
            VBox page = new VBox(16, Ui.label(name, "page-title"), content);
            page.getStyleClass().add("page");
            setCenter(page);
        });
        menu.getChildren().add(b);
        return b;
    }
    private static ScrollPane scroll(Node n) {
        ScrollPane s = new ScrollPane(n); s.setFitToWidth(true); return s;
    }
    private Node dashboard(Person user) {
        FlowPane tiles = new FlowPane(16, 16);
        Ui.safely(() -> {
            String[] s = votes.stats();
            String[] names = {"Students", "Elections", "Candidates", "Votes cast"};
            for (int i = 0; i < 4; i++) {
                VBox tile = new VBox(Ui.label(s[i], "number"), new Label(names[i]));
                tile.getStyleClass().add("card");
                tiles.getChildren().add(tile);
            }
        });
        return new VBox(16, new Label("Welcome, " + user.getFullName() + "."), tiles);
    }
    /** One section per position, one card per candidate. */
    private VBox ballot(Person user) {
        VBox box = new VBox(14);
        Ui.safely(() -> {
            Map<String, FlowPane> groups = new LinkedHashMap<>();
            for (String[] c : votes.ballot(user.getId())) {
                FlowPane group = groups.computeIfAbsent(c[1] + ": " + c[2], k -> {
                    FlowPane f = new FlowPane(14, 14);
                    box.getChildren().addAll(Ui.label(k, "section"), f);
                    return f;
                });
                VBox card = new VBox(8, Ui.label(c[3], "name"), new Label(c[4]), Ui.button("Vote", () -> {
                    if (!Ui.confirm("Vote for " + c[3] + " as " + c[2] + "? You cannot change it.")) return;
                    votes.vote(user.getId(), c[0]);
                    box.getChildren().setAll(ballot(user).getChildren());
                    Ui.info("Your vote was recorded.");
                }));
                card.getStyleClass().add("card");
                group.getChildren().add(card);
            }
            if (groups.isEmpty()) box.getChildren().add(new Label("There is nothing for you to vote on right now."));
        });
        return box;
    }
    /** A bar per candidate showing their share of the votes for that position. */
    private VBox results(Person user) {
        VBox box = new VBox(8);
        Ui.safely(() -> {
            List<String[]> rows = votes.results(user.isAdmin());
            Map<String, Integer> totals = new HashMap<>();
            for (String[] r : rows) totals.merge(r[0] + ": " + r[1], Integer.parseInt(r[3]), Integer::sum);
            String last = "";
            for (String[] r : rows) {
                String key = r[0] + ": " + r[1];
                if (!key.equals(last)) box.getChildren().add(Ui.label(last = key, "section"));
                ProgressBar bar = new ProgressBar(Integer.parseInt(r[3]) / (double) Math.max(1, totals.get(key)));
                bar.setPrefWidth(360);
                Label name = new Label(r[2]); name.setMinWidth(200);
                box.getChildren().add(new HBox(12, name, bar, new Label(r[3] + " votes")));
            }
            if (rows.isEmpty()) box.getChildren().add(new Label("Results appear after an election is closed."));
        });
        return box;
    }
    private Node passwordPage(Person user) {
        PasswordField current = new PasswordField(), next = new PasswordField(), confirm = new PasswordField();
        VBox form = new VBox(8, new Label("Current password"), current, new Label("New password"), next,
                new Label("Repeat new password"), confirm, Ui.button("Change password", () -> {
            new AuthService().changePassword(user.getId(), current.getText(), next.getText(), confirm.getText());
            current.clear(); next.clear(); confirm.clear();
            Ui.info("Password changed.");
        }));
        form.setMaxWidth(340);
        return form;
    }
}
