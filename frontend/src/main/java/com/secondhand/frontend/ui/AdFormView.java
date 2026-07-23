package com.secondhand.frontend.ui;

import com.secondhand.frontend.model.Models.*;
import com.secondhand.frontend.net.ApiClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.util.Arrays;
import java.util.List;

/**
 * سناریوی «ثبت آگهی جدید» و همچنین «ویرایش آگهی». هر دو حالت از یک فرم مشترک
 * استفاده می‌کنند؛ تفاوت فقط در این است که آیا اطلاعات قبلی از پیش پر شده‌اند و
 * درخواست نهایی POST است یا PUT.
 */
public final class AdFormView {

    private AdFormView() {
    }

    public static void openCreate() {
        Nav.show(build(null), "ثبت آگهی جدید");
    }

    public static void openEdit(AdvertisementResponse existing) {
        Nav.show(build(existing), "ویرایش آگهی");
    }

    private static Parent build(AdvertisementResponse existing) {
        boolean editMode = existing != null;
        BorderPane root = new BorderPane();
        root.setTop(NavBar.build());

        VBox form = new VBox(10);
        form.setPadding(new Insets(20));
        form.setMaxWidth(480);

        Label title = new Label(editMode ? "ویرایش آگهی" : "ثبت آگهی جدید");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField titleField = new TextField();
        titleField.setPromptText("عنوان آگهی");
        TextArea descField = new TextArea();
        descField.setPromptText("توضیحات");
        descField.setPrefRowCount(4);
        TextField priceField = new TextField();
        priceField.setPromptText("قیمت (تومان)");

        ComboBox<CategoryResponse> categoryBox = new ComboBox<>();
        categoryBox.setPromptText("دسته‌بندی را انتخاب کنید");
        ComboBox<CityResponse> cityBox = new ComboBox<>();
        cityBox.setPromptText("شهر را انتخاب کنید");

        TextField imagesField = new TextField();
        imagesField.setPromptText("آدرس تصاویر با کاما جدا شوند (اختیاری، مثال: img1.jpg,img2.jpg)");

        if (editMode) {
            titleField.setText(existing.title());
            descField.setText(existing.description());
            priceField.setText(String.valueOf((long) existing.price()));
        }

        Button submitBtn = new Button(editMode ? "ذخیره تغییرات" : "ثبت آگهی");
        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: red;");
        statusLabel.setWrapText(true);

        if (!editMode) {
            Label note = new Label("توجه: آگهی جدید ابتدا در وضعیت «در انتظار بررسی مدیر» ثبت می‌شود.");
            note.setStyle("-fx-text-fill: gray;");
            form.getChildren().add(note);
        }

        // بارگذاری دسته‌بندی‌ها و شهرها
        new Thread(() -> {
            try {
                List<CategoryResponse> categories = ApiClient.getList("/api/categories", CategoryResponse.class);
                List<CityResponse> cities = ApiClient.getList("/api/cities", CityResponse.class);
                Platform.runLater(() -> {
                    categoryBox.getItems().setAll(categories);
                    cityBox.getItems().setAll(cities);
                    if (editMode) {
                        categoryBox.getItems().stream()
                                .filter(c -> c.id().equals(existing.category().id())).findFirst()
                                .ifPresent(categoryBox::setValue);
                        cityBox.getItems().stream()
                                .filter(c -> c.id().equals(existing.city().id())).findFirst()
                                .ifPresent(cityBox::setValue);
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText("بارگذاری دسته‌بندی/شهر با خطا مواجه شد."));
            }
        }).start();

        submitBtn.setOnAction(e -> {
            String titleText = titleField.getText().trim();
            String descText = descField.getText().trim();
            String priceText = priceField.getText().trim();
            CategoryResponse category = categoryBox.getValue();
            CityResponse city = cityBox.getValue();

            if (titleText.isEmpty() || descText.isEmpty() || priceText.isEmpty() || category == null || city == null) {
                statusLabel.setText("همه فیلدهای الزامی (عنوان، توضیحات، قیمت، دسته‌بندی، شهر) را پر کنید.");
                return;
            }

            Double price;
            try {
                price = Double.parseDouble(priceText);
                if (price <= 0) throw new NumberFormatException();
            } catch (NumberFormatException nfe) {
                statusLabel.setText("قیمت باید یک عدد مثبت باشد.");
                return;
            }

            List<String> imagePaths = imagesField.getText().isBlank()
                    ? List.of()
                    : Arrays.stream(imagesField.getText().split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();

            submitBtn.setDisable(true);
            statusLabel.setText("در حال ذخیره...");

            final Double finalPrice = price;
            new Thread(() -> {
                try {
                    if (editMode) {
                        ApiClient.put("/api/ads/" + existing.id(),
                                new AdvertisementUpdateRequest(titleText, descText, finalPrice, category.id(), city.id()),
                                AdvertisementResponse.class);
                    } else {
                        ApiClient.post("/api/ads",
                                new AdvertisementCreateRequest(titleText, descText, finalPrice, category.id(), city.id(), imagePaths),
                                AdvertisementResponse.class);
                    }
                    Platform.runLater(() -> {
                        Alerts.info(editMode
                                ? "آگهی ویرایش شد و مجدداً برای بررسی مدیر ارسال شد."
                                : "آگهی با موفقیت ثبت شد و در انتظار بررسی مدیر است.");
                        MyAdsView.open();
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        submitBtn.setDisable(false);
                        statusLabel.setText(ex.getMessage());
                    });
                }
            }).start();
        });

        form.getChildren().addAll(title, titleField, descField, priceField, categoryBox, cityBox, imagesField, submitBtn, statusLabel);
        root.setCenter(form);
        return root;
    }
}
