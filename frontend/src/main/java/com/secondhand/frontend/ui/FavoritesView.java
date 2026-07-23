package com.secondhand.frontend.ui;

import com.secondhand.frontend.model.Models.AdvertisementSummaryResponse;
import com.secondhand.frontend.net.ApiClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * سناریوی «علاقه‌مندی‌ها»: نمایش آگهی‌هایی که کاربر ذخیره کرده و امکان حذف آن‌ها
 * از لیست.
 */
public final class FavoritesView {

    private FavoritesView() {
    }

    public static void open() {
        Nav.show(build(), "علاقه‌مندی‌ها");
    }

    private static Parent build() {
        BorderPane root = new BorderPane();
        root.setTop(NavBar.build());

        VBox content = new VBox(10);
        content.setPadding(new Insets(15));

        Label title = new Label("آگهی‌های مورد علاقه من");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label status = new Label("در حال بارگذاری...");

        ListView<AdvertisementSummaryResponse> listView = new ListView<>();
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(AdvertisementSummaryResponse item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label label = new Label(String.format("%s  —  %,.0f تومان  —  %s", item.title(), item.price(), item.cityName()));
                Button viewBtn = new Button("مشاهده");
                viewBtn.setOnAction(e -> AdDetailView.open(item.id()));
                Button removeBtn = new Button("حذف از علاقه‌مندی‌ها");
                removeBtn.setOnAction(e -> {
                    new Thread(() -> {
                        try {
                            ApiClient.delete("/api/favorites/" + item.id());
                            Platform.runLater(() -> getListView().getItems().remove(item));
                        } catch (Exception ex) {
                            Platform.runLater(() -> Alerts.error(ex));
                        }
                    }).start();
                });
                HBox row = new HBox(10, label, viewBtn, removeBtn);
                setGraphic(row);
            }
        });

        VBox.setVgrow(listView, javafx.scene.layout.Priority.ALWAYS);
        content.getChildren().addAll(title, status, listView);
        root.setCenter(content);

        new Thread(() -> {
            try {
                var favs = ApiClient.getList("/api/favorites", AdvertisementSummaryResponse.class);
                Platform.runLater(() -> {
                    listView.getItems().setAll(favs);
                    status.setText(favs.isEmpty() ? "لیست علاقه‌مندی‌های شما خالی است." : (favs.size() + " آگهی."));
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
}
