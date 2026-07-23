package com.secondhand.frontend.ui;

import com.secondhand.frontend.model.Models.ConversationResponse;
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
 * سناریوی «مشاهده لیست گفت‌وگوها». هر ردیف عنوان آگهی، نام طرف مقابل و آخرین پیام
 * را نشان می‌دهد؛ کلیک روی هر ردیف صفحه گفت‌وگو را باز می‌کند.
 */
public final class ChatListView {

    private ChatListView() {
    }

    public static void open() {
        Nav.show(build(), "گفت‌وگوها");
    }

    private static Parent build() {
        BorderPane root = new BorderPane();
        root.setTop(NavBar.build());

        VBox content = new VBox(10);
        content.setPadding(new Insets(15));

        Label title = new Label("گفت‌وگوهای من");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label status = new Label("در حال بارگذاری...");

        ListView<ConversationResponse> listView = new ListView<>();
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(ConversationResponse item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String last = item.lastMessage() == null ? "" : (" — " + item.lastMessage());
                    setText(String.format("آگهی: %s | طرف گفت‌وگو: %s%s", item.advertisementTitle(), item.otherUsername(), last));
                }
            }
        });
        listView.setOnMouseClicked(e -> {
            ConversationResponse selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                ChatView.open(selected.id(), selected.advertisementTitle(), selected.otherUsername());
            }
        });

        VBox.setVgrow(listView, javafx.scene.layout.Priority.ALWAYS);
        content.getChildren().addAll(title, status, listView);
        root.setCenter(content);

        new Thread(() -> {
            try {
                var chats = ApiClient.getList("/api/chats", ConversationResponse.class);
                Platform.runLater(() -> {
                    listView.getItems().setAll(chats);
                    status.setText(chats.isEmpty() ? "هنوز گفت‌وگویی ندارید." : (chats.size() + " گفت‌وگو."));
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
