package com.secondhand.frontend.ui;

import com.secondhand.frontend.model.Models.LoginRequest;
import com.secondhand.frontend.model.Models.LoginResponse;
import com.secondhand.frontend.net.ApiClient;
import com.secondhand.frontend.session.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * سناریوی ورود کاربر: کاربر نام کاربری/رمز عبور را وارد می‌کند، درخواست به Backend
 * ارسال می‌شود و بر اساس نقش کاربر (USER/ADMIN) به صفحه مناسب هدایت می‌شود.
 */
public final class LoginView {

    private LoginView() {
    }

    public static Parent build() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.CENTER);
        root.setMaxWidth(360);

        Label title = new Label("ورود به سامانه");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("نام کاربری");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("رمز عبور");

        Button loginBtn = new Button("ورود");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setDefaultButton(true);

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: red;");
        statusLabel.setWrapText(true);

        loginBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            if (username.isEmpty() || password.isEmpty()) {
                statusLabel.setText("نام کاربری و رمز عبور را وارد کنید.");
                return;
            }
            loginBtn.setDisable(true);
            statusLabel.setText("در حال ورود...");
            new Thread(() -> {
                try {
                    LoginResponse resp = ApiClient.post("/api/auth/login", new LoginRequest(username, password), LoginResponse.class);
                    SessionManager.getInstance().setSession(resp.token(), resp.userId(), resp.username(), resp.fullName(), resp.role());
                    javafx.application.Platform.runLater(() -> {
                        if (SessionManager.getInstance().isAdmin()) {
                            AdminPanelView.open();
                        } else {
                            AdListView.open();
                        }
                    });
                } catch (Exception ex) {
                    javafx.application.Platform.runLater(() -> {
                        loginBtn.setDisable(false);
                        statusLabel.setText(ex.getMessage());
                    });
                }
            }).start();
        });

        Hyperlink registerLink = new Hyperlink("حساب کاربری ندارید؟ ثبت‌نام کنید");
        registerLink.setOnAction(e -> Nav.show(RegisterView.build(), "ثبت‌نام"));

        Label hint = new Label("حساب مدیر پیش‌فرض: admin / admin123");
        hint.setStyle("-fx-text-fill: gray; -fx-font-size: 11px;");

        root.getChildren().addAll(title, usernameField, passwordField, loginBtn, statusLabel, registerLink, hint);
        return root;
    }

    public static void open() {
        Nav.show(build(), "ورود");
    }
}
