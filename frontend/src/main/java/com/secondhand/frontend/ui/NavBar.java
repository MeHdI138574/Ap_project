package com.secondhand.frontend.ui;

import com.secondhand.frontend.session.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * نوار بالای صفحه که در همه صفحه‌های داخل حساب کاربری (بعد از ورود) نمایش داده
 * می‌شود و امکان جابه‌جایی سریع بین بخش‌های مختلف سامانه را فراهم می‌کند.
 */
public final class NavBar {

    private NavBar() {
    }

    public static HBox build() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10));
        bar.setAlignment(Pos.CENTER_RIGHT);
        bar.setStyle("-fx-background-color: #2c3e50;");

        Button adsBtn = navButton("آگهی‌ها");
        adsBtn.setOnAction(e -> AdListView.open());

        Button myAdsBtn = navButton("آگهی‌های من");
        myAdsBtn.setOnAction(e -> MyAdsView.open());

        Button createBtn = navButton("ثبت آگهی جدید");
        createBtn.setOnAction(e -> AdFormView.openCreate());

        Button favBtn = navButton("علاقه‌مندی‌ها");
        favBtn.setOnAction(e -> FavoritesView.open());

        Button chatBtn = navButton("گفتگوها");
        chatBtn.setOnAction(e -> ChatListView.open());

        bar.getChildren().addAll(adsBtn, myAdsBtn, createBtn, favBtn, chatBtn);

        if (SessionManager.getInstance().isAdmin()) {
            Button adminBtn = navButton("پنل مدیریت");
            adminBtn.setOnAction(e -> AdminPanelView.open());
            bar.getChildren().add(adminBtn);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label who = new Label(SessionManager.getInstance().getFullName()
                + " (" + (SessionManager.getInstance().isAdmin() ? "مدیر" : "کاربر عادی") + ")");
        who.setStyle("-fx-text-fill: white;");

        Button logoutBtn = navButton("خروج");
        logoutBtn.setOnAction(e -> {
            SessionManager.getInstance().clear();
            Nav.show(LoginView.build(), "ورود");
        });

        bar.getChildren().addAll(spacer, who, logoutBtn);
        return bar;
    }

    private static Button navButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;");
        return b;
    }
}
