package com.secondhand.frontend.ui;

import com.secondhand.frontend.net.ApiException;
import javafx.geometry.NodeOrientation;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/**
 * نمایش پیام‌های خطا و موفقیت به کاربر. طبق راهنمای پروژه، خطاهای دریافتی از
 * Backend نباید نادیده گرفته شوند و باید به شکل قابل فهم به کاربر نشان داده شوند.
 */
public final class Alerts {

    private Alerts() {
    }

    public static void error(Throwable t) {
        String message = (t instanceof ApiException) ? t.getMessage() : "خطای غیرمنتظره: " + t.getMessage();
        show(Alert.AlertType.ERROR, "خطا", message);
    }

    public static void error(String message) {
        show(Alert.AlertType.ERROR, "خطا", message);
    }

    public static void info(String message) {
        show(Alert.AlertType.INFORMATION, "پیام سیستم", message);
    }

    public static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.getDialogPane().setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        alert.setHeaderText(null);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.YES;
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.getDialogPane().setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
