package com.secondhand.frontend.ui;

import com.secondhand.frontend.model.Models.AdvertisementSummaryResponse;
import com.secondhand.frontend.model.Models.CategoryResponse;
import com.secondhand.frontend.model.Models.CityResponse;
import com.secondhand.frontend.net.ApiClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * سناریوی «مشاهده و جست‌وجوی آگهی‌ها»: لیست آگهی‌های فعال به همراه امکان جست‌وجو
 * بر اساس کلمه کلیدی و فیلتر بر اساس دسته‌بندی، شهر و بازه قیمت.
 */
public final class AdListView {

    private AdListView() {
    }

    public static Parent build() {
        BorderPane root = new BorderPane();
        root.setTop(NavBar.build());

        TextField keywordField = new TextField();
        keywordField.setPromptText("جست‌وجو در عنوان و توضیحات...");

        ComboBox<CategoryResponse> categoryBox = new ComboBox<>();
        categoryBox.setPromptText("همه دسته‌بندی‌ها");
        ComboBox<CityResponse> cityBox = new ComboBox<>();
        cityBox.setPromptText("همه شهرها");

        TextField minPriceField = new TextField();
        minPriceField.setPromptText("حداقل قیمت");
        minPriceField.setPrefWidth(110);
        TextField maxPriceField = new TextField();
        maxPriceField.setPromptText("حداکثر قیمت");
        maxPriceField.setPrefWidth(110);

        ComboBox<String> sortBox = new ComboBox<>();
        sortBox.getItems().addAll("جدیدترین", "ارزان‌ترین", "گران‌ترین");
        sortBox.getSelectionModel().selectFirst();

        Button searchBtn = new Button("اعمال فیلتر");

        HBox filterBar = new HBox(8, keywordField, categoryBox, cityBox, minPriceField, maxPriceField, sortBox, searchBtn);
        filterBar.setPadding(new Insets(10));

        ListView<AdvertisementSummaryResponse> listView = new ListView<>();
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(AdvertisementSummaryResponse item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%s  —  %,.0f تومان  —  %s / %s",
                            item.title(), item.price(), item.categoryName(), item.cityName()));
                }
            }
        });
        listView.setOnMouseClicked(e -> {
            AdvertisementSummaryResponse selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null && e.getClickCount() == 1) {
                AdDetailView.open(selected.id());
            }
        });

        Label statusLabel = new Label("در حال بارگذاری...");

        VBox center = new VBox(8, filterBar, statusLabel, listView);
        VBox.setVgrow(listView, javafx.scene.layout.Priority.ALWAYS);
        root.setCenter(center);

        // بارگذاری دسته‌بندی‌ها و شهرها برای فیلتر
        new Thread(() -> {
            try {
                List<CategoryResponse> categories = ApiClient.getList("/api/categories", CategoryResponse.class);
                List<CityResponse> cities = ApiClient.getList("/api/cities", CityResponse.class);
                Platform.runLater(() -> {
                    categoryBox.getItems().add(null);
                    categoryBox.getItems().addAll(categories);
                    cityBox.getItems().add(null);
                    cityBox.getItems().addAll(cities);
                });
            } catch (Exception ignored) {
                // اگر دسته‌بندی/شهر بارگذاری نشد، فیلتر بدون آن‌ها هم قابل استفاده است
            }
        }).start();

        Runnable doSearch = () -> {
            statusLabel.setText("در حال بارگذاری...");
            String keyword = keywordField.getText().trim();
            CategoryResponse category = categoryBox.getValue();
            CityResponse city = cityBox.getValue();
            String minPrice = minPriceField.getText().trim();
            String maxPrice = maxPriceField.getText().trim();
            String sort = switch (sortBox.getValue() == null ? "" : sortBox.getValue()) {
                case "ارزان‌ترین" -> "price_asc";
                case "گران‌ترین" -> "price_desc";
                default -> "newest";
            };

            StringBuilder query = new StringBuilder("/api/ads?sort=").append(sort);
            if (!keyword.isEmpty()) query.append("&keyword=").append(encode(keyword));
            if (category != null) query.append("&categoryId=").append(category.id());
            if (city != null) query.append("&cityId=").append(city.id());
            if (!minPrice.isEmpty()) query.append("&minPrice=").append(encode(minPrice));
            if (!maxPrice.isEmpty()) query.append("&maxPrice=").append(encode(maxPrice));

            new Thread(() -> {
                try {
                    List<AdvertisementSummaryResponse> ads = ApiClient.getList(query.toString(), AdvertisementSummaryResponse.class);
                    Platform.runLater(() -> {
                        listView.getItems().setAll(ads);
                        statusLabel.setText(ads.isEmpty() ? "آگهی‌ای یافت نشد." : (ads.size() + " آگهی یافت شد."));
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        statusLabel.setText("خطا در بارگذاری آگهی‌ها.");
                        Alerts.error(ex);
                    });
                }
            }).start();
        };

        searchBtn.setOnAction(e -> doSearch.run());
        doSearch.run();

        return root;
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    public static void open() {
        Nav.show(build(), "آگهی‌ها");
    }
}
