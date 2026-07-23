package com.secondhand.frontend.ui;

import com.secondhand.frontend.model.Models.AdvertisementSummaryResponse;
import com.secondhand.frontend.net.ApiClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

/**
 * سناریوی «مشاهده آگهی‌های خودم». کلیک روی هر آگهی به صفحه جزئیات می‌رود که از
 * آنجا امکان ویرایش/حذف/فروخته‌شده‌کردن (چون کاربر صاحب آگهی است) در دسترس است.
 */
public final class MyAdsView {

    private MyAdsView() {
    }

    public static void open() {
        Nav.show(build(), "آگهی‌های من");
    }

    private static Parent build() {
        BorderPane root = new BorderPane();
        root.setTop(NavBar.build());

        VBox content = new VBox(10);
        content.setPadding(new Insets(15));

        Label title = new Label("آگهی‌های ثبت‌شده توسط من");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label status = new Label("در حال بارگذاری...");

        ListView<AdvertisementSummaryResponse> listView = new ListView<>();
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(AdvertisementSummaryResponse item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%s  —  %,.0f تومان  —  وضعیت: %s", item.title(), item.price(), statusFa(item.status())));
                }
            }
        });
        listView.setOnMouseClicked(e -> {
            AdvertisementSummaryResponse selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                AdDetailView.open(selected.id());
            }
        });

        VBox.setVgrow(listView, javafx.scene.layout.Priority.ALWAYS);
        content.getChildren().addAll(title, status, listView);
        root.setCenter(content);

        new Thread(() -> {
            try {
                var ads = ApiClient.getList("/api/ads/my", AdvertisementSummaryResponse.class);
                Platform.runLater(() -> {
                    listView.getItems().setAll(ads);
                    status.setText(ads.isEmpty() ? "هنوز آگهی‌ای ثبت نکرده‌اید." : (ads.size() + " آگهی."));
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    status.setText("خطا در بارگذاری.");
                    Alerts.error(ex);
                });
            }
        }).start();

        return root;
    }

    private static String statusFa(String status) {
        return switch (status) {
            case "PENDING" -> "در انتظار بررسی";
            case "ACTIVE" -> "فعال";
            case "REJECTED" -> "رد شده";
            case "DELETED" -> "حذف شده";
            case "SOLD" -> "فروخته شده";
            default -> status;
        };
    }
}
