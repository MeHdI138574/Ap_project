package com.secondhand.frontend;

import com.secondhand.frontend.ui.LoginView;
import com.secondhand.frontend.ui.Nav;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * نقطه ورود اصلی Frontend (JavaFX). این کلاس همان‌طور که در pom.xml (javafx-maven-plugin)
 * به عنوان mainClass معرفی شده، با اجرای دستور «mvn javafx:run» راه‌اندازی می‌شود.
 * برنامه با صفحه ورود شروع می‌شود.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        Nav.init(primaryStage);
        Nav.show(LoginView.build(), "ورود");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
