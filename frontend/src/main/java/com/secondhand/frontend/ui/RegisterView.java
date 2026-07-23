package com.secondhand.frontend.ui;

import com.secondhand.frontend.model.Models.RegisterRequest;
import com.secondhand.frontend.model.Models.UserResponse;
import com.secondhand.frontend.net.ApiClient;
import javafx.application.Platform;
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
 * سناریوی ثبت‌نام کاربر جدید. اطلاعات اصلی (نام، نام کاربری، رمز عبور، شماره تماس)
 * را می‌گیرد، خالی نبودن آن‌ها را در Frontend بررسی می‌کند و درخواست را به Backend
 * می‌فرستد. اعتبارسنجی اصلی (یکتا بودن نام کاربری/شماره تماس) در سمت Backend انجام
 * می‌شود.
 */
public final class RegisterView {

    private RegisterView() {
    }

    public static Parent build() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.CENTER);
        root.setMaxWidth(380);

        Label title = new Label("ثبت‌نام در سامانه");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("نام و نام خانوادگی");
        TextField usernameField = new TextField();
        usernameField.setPromptText("نام کاربری");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("رمز عبور");
        TextField phoneField = new TextField();
        phoneField.setPromptText("شماره تماس");
        TextField emailField = new TextField();
        emailField.setPromptText("ایمیل (اختیاری)");

        Button registerBtn = new Button("ثبت‌نام");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setDefaultButton(true);

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: red;");
        statusLabel.setWrapText(true);

        registerBtn.setOnAction(e -> {
            String fullName = fullNameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty() || phone.isEmpty()) {
                statusLabel.setText("لطفاً همه فیلدهای الزامی را پر کنید.");
                return;
            }

            registerBtn.setDisable(true);
            statusLabel.setText("در حال ثبت‌نام...");
            new Thread(() -> {
                try {
                    ApiClient.post("/api/auth/register",
                            new RegisterRequest(fullName, username, password, phone, email.isEmpty() ? null : email),
                            UserResponse.class);
                    Platform.runLater(() -> {
                        Alerts.info("ثبت‌نام با موفقیت انجام شد. اکنون می‌توانید وارد شوید.");
                        LoginView.open();
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        registerBtn.setDisable(false);
                        statusLabel.setText(ex.getMessage());
                    });
                }
            }).start();
        });

        Hyperlink backToLogin = new Hyperlink("قبلاً ثبت‌نام کرده‌اید؟ وارد شوید");
        backToLogin.setOnAction(e -> LoginView.open());

        root.getChildren().addAll(title, fullNameField, usernameField, passwordField, phoneField, emailField,
                registerBtn, statusLabel, backToLogin);
        return root;
    }
}
