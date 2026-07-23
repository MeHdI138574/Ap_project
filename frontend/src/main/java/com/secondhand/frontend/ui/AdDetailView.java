package com.secondhand.frontend.ui;

import com.secondhand.frontend.model.Models.*;
import com.secondhand.frontend.net.ApiClient;
import com.secondhand.frontend.session.SessionManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Optional;

/**
 * سناریوی «مشاهده جزئیات آگهی». بسته به اینکه بیننده صاحب آگهی است یا نه، دکمه‌های
 * متفاوتی نمایش داده می‌شود: صاحب آگهی می‌تواند ویرایش/حذف/فروخته‌شده کند، سایر
 * کاربران می‌توانند علاقه‌مند کنند، گفت‌وگو شروع کنند یا به فروشنده امتیاز دهند.
 */
public final class AdDetailView {

    private AdDetailView() {
    }

    public static void open(Long adId) {
        Nav.show(build(adId), "جزئیات آگهی");
    }

    private static Parent build(Long adId) {
        BorderPane root = new BorderPane();
        root.setTop(NavBar.build());

        VBox content = new VBox(12);
        content.setPadding(new Insets(20));
        content.getChildren().add(new Label("در حال بارگذاری..."));
        root.setCenter(content);

        new Thread(() -> {
            try {
                AdvertisementResponse ad = ApiClient.get("/api/ads/" + adId, AdvertisementResponse.class);
                Platform.runLater(() -> render(content, ad));
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    content.getChildren().setAll(new Label("آگهی یافت نشد یا خطایی رخ داد."));
                    Alerts.error(ex);
                });
            }
        }).start();

        return root;
    }

    private static void render(VBox content, AdvertisementResponse ad) {
        content.getChildren().clear();

        Label title = new Label(ad.title());
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label price = new Label(String.format("%,.0f تومان", ad.price()));
        price.setStyle("-fx-font-size: 18px; -fx-text-fill: #27ae60;");

        Label meta = new Label("دسته‌بندی: " + ad.category().name() + "   |   شهر: " + ad.city().name()
                + "   |   وضعیت: " + statusFa(ad.status()));

        if (ad.rejectionReason() != null && !ad.rejectionReason().isBlank()) {
            Label reject = new Label("دلیل رد مدیر: " + ad.rejectionReason());
            reject.setStyle("-fx-text-fill: red;");
            content.getChildren().add(reject);
        }

        TextArea description = new TextArea(ad.description());
        description.setEditable(false);
        description.setWrapText(true);
        description.setPrefRowCount(5);

        String imagesText = ad.images() == null || ad.images().isEmpty()
                ? "بدون تصویر"
                : String.join(" ، ", ad.images());
        Label images = new Label("تصاویر: " + imagesText);
        images.setWrapText(true);

        UserResponse owner = ad.owner();
        Label ownerLabel = new Label(String.format("فروشنده: %s  (میانگین امتیاز: %.1f از %d نظر)",
                owner == null ? "-" : owner.fullName(),
                owner == null ? 0.0 : owner.averageRating(),
                owner == null ? 0 : owner.ratingCount()));

        HBox actions = new HBox(10);
        boolean isOwner = owner != null && owner.id().equals(SessionManager.getInstance().getUserId());

        if (isOwner) {
            Button editBtn = new Button("ویرایش آگهی");
            editBtn.setOnAction(e -> AdFormView.openEdit(ad));

            Button deleteBtn = new Button("حذف آگهی");
            deleteBtn.setOnAction(e -> {
                if (Alerts.confirm("آیا از حذف این آگهی مطمئن هستید؟")) {
                    runAsync(() -> ApiClient.delete("/api/ads/" + ad.id()), () -> {
                        Alerts.info("آگهی حذف شد.");
                        AdListView.open();
                    });
                }
            });

            Button soldBtn = new Button("علامت‌گذاری به عنوان فروخته‌شده");
            soldBtn.setDisable(!"ACTIVE".equals(ad.status()));
            soldBtn.setOnAction(e -> runAsync(
                    () -> ApiClient.put("/api/ads/" + ad.id() + "/sold", null, AdvertisementResponse.class),
                    () -> {
                        Alerts.info("وضعیت آگهی به «فروخته‌شده» تغییر یافت.");
                        open(ad.id());
                    }));

            actions.getChildren().addAll(editBtn, deleteBtn, soldBtn);
        } else {
            Button favBtn = new Button("افزودن به علاقه‌مندی‌ها");
            favBtn.setOnAction(e -> runAsync(() -> ApiClient.post("/api/favorites/" + ad.id(), null),
                    () -> Alerts.info("به علاقه‌مندی‌ها اضافه شد.")));

            Button chatBtn = new Button("شروع گفت‌وگو با فروشنده");
            chatBtn.setOnAction(e -> {
                TextInputDialog dialog = new TextInputDialog();
                dialog.getDialogPane().setNodeOrientation(javafx.geometry.NodeOrientation.RIGHT_TO_LEFT);
                dialog.setTitle("شروع گفت‌وگو");
                dialog.setHeaderText(null);
                dialog.setContentText("متن پیام:");
                Optional<String> result = dialog.showAndWait();
                result.filter(m -> !m.isBlank()).ifPresent(messageText ->
                        runAsync(() -> ApiClient.post("/api/chats",
                                        new StartConversationRequest(ad.id(), messageText), ConversationResponse.class),
                                () -> {
                                    Alerts.info("پیام ارسال شد.");
                                    ChatListView.open();
                                }));
            });

            Button rateBtn = new Button("امتیازدهی به فروشنده");
            rateBtn.setOnAction(e -> showRatingDialog(ad.id()));

            actions.getChildren().addAll(favBtn, chatBtn, rateBtn);
        }

        content.getChildren().addAll(title, price, meta, description, images, ownerLabel, actions);
    }

    private static void showRatingDialog(Long adId) {
        Dialog<RatingRequest> dialog = new Dialog<>();
        dialog.getDialogPane().setNodeOrientation(javafx.geometry.NodeOrientation.RIGHT_TO_LEFT);
        dialog.setTitle("امتیازدهی به فروشنده");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<Integer> scoreBox = new ComboBox<>();
        scoreBox.getItems().addAll(1, 2, 3, 4, 5);
        scoreBox.getSelectionModel().select(Integer.valueOf(5));
        TextArea comment = new TextArea();
        comment.setPromptText("نظر (اختیاری)");
        comment.setPrefRowCount(3);

        VBox box = new VBox(8, new Label("امتیاز (۱ تا ۵):"), scoreBox, new Label("نظر:"), comment);
        box.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(bt -> bt == ButtonType.OK
                ? new RatingRequest(scoreBox.getValue(), comment.getText())
                : null);

        Optional<RatingRequest> result = dialog.showAndWait();
        result.ifPresent(req -> runAsync(
                () -> ApiClient.post("/api/ads/" + adId + "/ratings", req, RatingResponse.class),
                () -> Alerts.info("امتیاز شما ثبت شد.")));
    }

    private static String statusFa(String status) {
        return switch (status) {
            case "PENDING" -> "در انتظار بررسی مدیر";
            case "ACTIVE" -> "فعال";
            case "REJECTED" -> "رد شده";
            case "DELETED" -> "حذف شده";
            case "SOLD" -> "فروخته شده";
            default -> status;
        };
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
