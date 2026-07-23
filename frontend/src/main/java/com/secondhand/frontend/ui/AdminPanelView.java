package com.secondhand.frontend.ui;

import com.secondhand.frontend.model.Models.AdvertisementSummaryResponse;
import com.secondhand.frontend.model.Models.RejectRequest;
import com.secondhand.frontend.model.Models.UserResponse;
import com.secondhand.frontend.net.ApiClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Optional;

/**
 * پنل مدیریت: تب اول برای بررسی (تایید/رد/حذف) آگهی‌های در انتظار بررسی و تب دوم
 * برای مدیریت کاربران (مسدودسازی / فعال‌سازی مجدد). فقط برای کاربرانی که نقش ADMIN
 * دارند در NavBar قابل دسترسی است؛ کنترل واقعی دسترسی هم در Backend انجام می‌شود.
 */
public final class AdminPanelView {

    private AdminPanelView() {
    }

    public static void open() {
        Nav.show(build(), "پنل مدیریت");
    }

    private static Parent build() {
        BorderPane root = new BorderPane();
        root.setTop(NavBar.build());

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        Tab pendingTab = new Tab("آگهی‌های در انتظار بررسی", buildPendingAdsTab());
        Tab usersTab = new Tab("مدیریت کاربران", buildUsersTab());
        tabs.getTabs().addAll(pendingTab, usersTab);

        root.setCenter(tabs);
        return root;
    }

    private static Parent buildPendingAdsTab() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        Label status = new Label("در حال بارگذاری...");

        ListView<AdvertisementSummaryResponse> listView = new ListView<>();
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(AdvertisementSummaryResponse item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                Label label = new Label(String.format("%s — %,.0f تومان — %s / %s",
                        item.title(), item.price(), item.categoryName(), item.cityName()));

                Button viewBtn = new Button("مشاهده جزئیات");
                viewBtn.setOnAction(e -> AdDetailView.open(item.id()));

                Button approveBtn = new Button("تایید");
                approveBtn.setOnAction(e -> runAsync(
                        () -> ApiClient.put("/api/admin/ads/" + item.id() + "/approve"),
                        () -> { Alerts.info("آگهی تایید شد."); AdminPanelView.open(); }));

                Button rejectBtn = new Button("رد");
                rejectBtn.setOnAction(e -> {
                    TextInputDialog dialog = new TextInputDialog();
                    dialog.getDialogPane().setNodeOrientation(javafx.geometry.NodeOrientation.RIGHT_TO_LEFT);
                    dialog.setTitle("رد آگهی");
                    dialog.setHeaderText(null);
                    dialog.setContentText("دلیل رد را وارد کنید:");
                    Optional<String> reason = dialog.showAndWait();
                    reason.filter(r -> !r.isBlank()).ifPresent(r -> runAsync(
                            () -> ApiClient.put("/api/admin/ads/" + item.id() + "/reject", new RejectRequest(r)),
                            () -> { Alerts.info("آگهی رد شد."); AdminPanelView.open(); }));
                });

                Button deleteBtn = new Button("حذف");
                deleteBtn.setOnAction(e -> {
                    if (Alerts.confirm("آیا از حذف این آگهی مطمئن هستید؟")) {
                        runAsync(() -> ApiClient.delete("/api/admin/ads/" + item.id()),
                                () -> { Alerts.info("آگهی حذف شد."); AdminPanelView.open(); });
                    }
                });

                HBox row = new HBox(8, label, viewBtn, approveBtn, rejectBtn, deleteBtn);
                setGraphic(row);
            }
        });

        VBox.setVgrow(listView, javafx.scene.layout.Priority.ALWAYS);
        content.getChildren().addAll(status, listView);

        new Thread(() -> {
            try {
                var ads = ApiClient.getList("/api/admin/ads/pending", AdvertisementSummaryResponse.class);
                Platform.runLater(() -> {
                    listView.getItems().setAll(ads);
                    status.setText(ads.isEmpty() ? "آگهی‌ای در انتظار بررسی نیست." : (ads.size() + " آگهی در انتظار بررسی."));
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    status.setText("خطا در بارگذاری.");
                    Alerts.error(ex);
                });
            }
        }).start();

        return content;
    }

    private static Parent buildUsersTab() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        Label status = new Label("در حال بارگذاری...");

        ListView<UserResponse> listView = new ListView<>();
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(UserResponse item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                Label label = new Label(String.format("%s (%s) — نقش: %s — وضعیت: %s",
                        item.fullName(), item.username(), item.role().equals("ADMIN") ? "مدیر" : "کاربر عادی",
                        item.status().equals("ACTIVE") ? "فعال" : "مسدود"));

                HBox row = new HBox(8, label);

                if (!item.role().equals("ADMIN")) {
                    if (item.status().equals("ACTIVE")) {
                        Button blockBtn = new Button("مسدود کردن");
                        blockBtn.setOnAction(e -> runAsync(
                                () -> ApiClient.put("/api/admin/users/" + item.id() + "/block"),
                                () -> { Alerts.info("کاربر مسدود شد."); AdminPanelView.open(); }));
                        row.getChildren().add(blockBtn);
                    } else {
                        Button unblockBtn = new Button("فعال‌سازی مجدد");
                        unblockBtn.setOnAction(e -> runAsync(
                                () -> ApiClient.put("/api/admin/users/" + item.id() + "/unblock"),
                                () -> { Alerts.info("کاربر فعال شد."); AdminPanelView.open(); }));
                        row.getChildren().add(unblockBtn);
                    }
                }
                setGraphic(row);
            }
        });

        VBox.setVgrow(listView, javafx.scene.layout.Priority.ALWAYS);
        content.getChildren().addAll(status, listView);

        new Thread(() -> {
            try {
                var users = ApiClient.getList("/api/admin/users", UserResponse.class);
                Platform.runLater(() -> {
                    listView.getItems().setAll(users);
                    status.setText(users.size() + " کاربر.");
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    status.setText("خطا در بارگذاری.");
                    Alerts.error(ex);
                });
            }
        }).start();

        return content;
    }

    private static void runAsync(Runnable action, Runnable onSuccess) {
        new Thread(() -> {
            try {
                action.run();
                Platform.runLater(onSuccess);
            } catch (Exception ex) {
                Platform.runLater(() -> Alerts.error(ex));
            }
        }).start();
    }
}
