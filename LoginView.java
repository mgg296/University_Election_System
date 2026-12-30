package com.studentunion.ui;
import com.studentunion.model.Person;
import com.studentunion.service.AuthService;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;

class LoginView extends HBox {
    LoginView(Consumer<Person> onLogin) {
        ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("/com/studentunion/logo.jpg")));
        logo.setFitWidth(220); logo.setPreserveRatio(true);
        VBox brand = new VBox(18, logo, Ui.label("Wolaita Sodo University", "brand-title"),
                Ui.label("Student Union elections", "brand-sub"));
        brand.getStyleClass().add("brand");
        brand.setAlignment(Pos.CENTER);
        brand.setPrefWidth(480);

        TextField id = new TextField(); id.setPromptText("Student ID or admin ID");
        PasswordField password = new PasswordField(); password.setPromptText("Password");
        Button login = Ui.button("Log in", () -> {
            if (id.getText().isBlank() || password.getText().isEmpty())
                throw new IllegalArgumentException("Enter your ID and password.");
            AuthService auth = new AuthService();
            auth.ensureAdmin();
            onLogin.accept(auth.login(id.getText(), password.getText()));
        });
        login.setDefaultButton(true);
        HBox buttons = new HBox(10, login,
                Ui.quiet("Clear", () -> { id.clear(); password.clear(); }), Ui.quiet("Exit", Platform::exit));
        VBox form = new VBox(10, Ui.label("Log in", "page-title"), new Label("ID"), id,
                new Label("Password"), password, buttons);
        form.setMaxSize(340, Region.USE_PREF_SIZE);
        StackPane right = new StackPane(form);
        HBox.setHgrow(right, Priority.ALWAYS);
        getChildren().addAll(brand, right);
    }
}
