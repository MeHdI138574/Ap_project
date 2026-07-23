package com.secondhand.frontend.ui;

import javafx.geometry.NodeOrientation;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * یک Stage و Scene واحد در طول اجرای برنامه استفاده می‌شود و صفحه‌ها فقط ریشه
 * (root) آن Scene را عوض می‌کنند. این روش ساده‌ترین راه برای جابه‌جایی بین صفحه‌های
 * مختلف در یک برنامه JavaFX تک‌پنجره‌ای است.
 */
public final class Nav {

    private static Stage stage;
    private static Scene scene;

    private Nav() {
    }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void show(Parent root, String pageTitle) {
        root.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        if (scene == null) {
            scene = new Scene(root, 960, 640);
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
        stage.setTitle("سامانه ثبت آگهی خرید و فروش دست دوم" + (pageTitle == null ? "" : " | " + pageTitle));
        stage.show();
    }
}
