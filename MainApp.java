package com.studentunion.ui;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Scene scene;
    @Override public void start(Stage stage) {
        scene = new Scene(new javafx.scene.layout.Pane(), 1100, 720);
        scene.getStylesheets().add(getClass().getResource("/com/studentunion/theme.css").toExternalForm());
        showLogin();
        stage.setTitle("Wolaita Sodo University Student Union Voting");
        stage.setScene(scene);
        stage.show();
    }
    private void showLogin() { scene.setRoot(new LoginView(user -> scene.setRoot(new Shell(user, this::showLogin)))); }
    public static void main(String[] args) { launch(args); }
}
