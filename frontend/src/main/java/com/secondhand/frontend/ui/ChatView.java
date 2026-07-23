package com.secondhand.frontend.ui;

import com.secondhand.frontend.model.Models.MessageRequest;
import com.secondhand.frontend.model.Models.MessageResponse;
import com.secondhand.frontend.net.ApiClient;
import com.secondhand.frontend.session.SessionManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;

/**
 * سناریوی «ارسال و مشاهده پیام‌ها» برای یک گفت‌وگوی مشخص. طبق راهنمای پروژه، چت
 * لحظه‌ای الزامی نیست؛ کافی است پیام‌ها هنگام باز کردن صفحه بارگذاری شوند و امکان
 * ارسال پیام جدید وجود داشته باشد.
 */
public final class ChatView {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ChatView() {
    }

    public static void open(Long conversationId, String adTitle, String otherUsername) {
        Nav.show(build(conversationId, adTitle, otherUsername), "گفت‌وگو");
    }

    private static Parent build(Long conversationId, String adTitle, String otherUsername) {
        BorderPane root = new BorderPane();
        root.setTop(NavBar.build());

        VBox content = new VBox(10);
        content.setPadding(new Insets(15));

        Label header = new Label("گفت‌وگو درباره آگهی «" + adTitle + "» با " + otherUsername);
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ListView<MessageResponse> messagesView = new ListView<>();
        messagesView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(MessageResponse item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    boolean mine = item.senderId().equals(SessionManager.getInstance().getUserId());
                    String who = mine ? "من" : item.senderUsername();
                    setText(String.format("[%s] %s: %s", item.sentAt().format(TIME_FMT), who, item.content()));
                }
            }
        });
        VBox.setVgrow(messagesView, Priority.ALWAYS);

        TextField messageField = new TextField();
        messageField.setPromptText("پیام خود را بنویسید...");
        HBox.setHgrow(messageField, Priority.ALWAYS);
        Button sendBtn = new Button("ارسال");

        Runnable reload = () -> new Thread(() -> {
            try {
                var messages = ApiClient.getList("/api/chats/" + conversationId + "/messages", MessageResponse.class);
                Platform.runLater(() -> {
                    messagesView.getItems().setAll(messages);
                    if (!messages.isEmpty()) {
                        messagesView.scrollTo(messages.size() - 1);
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> Alerts.error(ex));
            }
        }).start();

        sendBtn.setOnAction(e -> {
            String text = messageField.getText().trim();
            if (text.isEmpty()) {
                return;
            }
            sendBtn.setDisable(true);
            new Thread(() -> {
                try {
                    ApiClient.post("/api/chats/" + conversationId + "/messages", new MessageRequest(text), MessageResponse.class);
                    Platform.runLater(() -> {
                        messageField.clear();
                        sendBtn.setDisable(false);
                        reload.run();
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        sendBtn.setDisable(false);
                        Alerts.error(ex);
                    });
                }
            }).start();
        });
        messageField.setOnAction(e -> sendBtn.fire());

        HBox sendBar = new HBox(8, messageField, sendBtn);

        content.getChildren().addAll(header, messagesView, sendBar);
        root.setCenter(content);

        reload.run();
        return root;
    }
}
