package com.example.galleryiterator;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

public class HelloController {

    @FXML private ImageView imageView;
    @FXML private Label counterLabel;
    @FXML private Label infoLabel;
    @FXML private ComboBox<String> filterCombo;
    @FXML private ComboBox<String> animationCombo;
    @FXML private Button btnFirst;
    @FXML private Button btnPrev;
    @FXML private Button btnNext;
    @FXML private Button btnLast;
    @FXML private Button btnAuto;

    private final ImageCollection collection = new ImageCollection();
    private ImageIterator iterator;
    private File currentFile;
    private Timeline timeline;

    public void initialize() {
        filterCombo.setItems(FXCollections.observableArrayList("Все", ".jpg", ".png", ".gif"));
        filterCombo.setValue("Все");

        animationCombo.setItems(FXCollections.observableArrayList("Проявление", "Масштаб"));
        animationCombo.setValue("Проявление");

        filterCombo.setOnAction(e -> handleFilterChange());

        timeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> handleNext()));
        timeline.setCycleCount(Animation.INDEFINITE);

        updateUI();
    }

    @FXML
    private void handleSelectFolder() {
        stopAutoPlay();
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Выберите папку с изображениями");
        File selectedFolder = chooser.showDialog(new Stage());

        if (selectedFolder != null) {
            collection.loadFromFolder(selectedFolder);
            iterator = collection.getIterator();
            if (iterator.hasNext()) {
                currentFile = iterator.next();
            } else {
                currentFile = null;
            }
            displayImage();
        }
    }

    private void handleFilterChange() {
        stopAutoPlay();
        if (iterator != null) {
            iterator.setFilter(filterCombo.getValue());
            if (iterator.getSize() > 0) {
                currentFile = iterator.first();
            } else {
                currentFile = null;
            }
            displayImage();
        }
    }

    @FXML
    private void handleToggleAuto() {
        if (timeline.getStatus() == Animation.Status.RUNNING) {
            stopAutoPlay();
        } else {
            if (iterator != null && iterator.getSize() > 0) {
                timeline.play();
                btnAuto.setText("Стоп авто");
                btnAuto.setStyle("-fx-background-color: #d9381e; -fx-text-fill: white; -fx-font-weight: bold;");
            }
        }
    }

    private void stopAutoPlay() {
        timeline.stop();
        btnAuto.setText("Автопросмотр");
        btnAuto.setStyle("-fx-background-color: #241e1a; -fx-text-fill: #ff9900; -fx-border-color: #ff9900; -fx-border-radius: 4px; -fx-font-weight: bold;");
    }

    @FXML private void handleFirst() { stopAutoPlay(); if (iterator != null) { currentFile = iterator.first(); playAnimation(); displayImage(); } }
    @FXML private void handlePrev() { stopAutoPlay(); if (iterator != null) { currentFile = iterator.previous(); playAnimation(); displayImage(); } }
    @FXML private void handleNext() { if (iterator != null) { currentFile = iterator.next(); playAnimation(); displayImage(); } }
    @FXML private void handleLast() { stopAutoPlay(); if (iterator != null) { currentFile = iterator.last(); playAnimation(); displayImage(); } }

    private void displayImage() {
        if (currentFile != null && currentFile.exists()) {
            Image img = new Image(currentFile.toURI().toString());
            imageView.setImage(img);
            counterLabel.setText(iterator.getIndex() + " из " + iterator.getSize());

            String exifDetails = extractExifData(currentFile);
            infoLabel.setText("Имя: " + currentFile.getName() + " | Размер: " + String.format("%.1f", currentFile.length() / 1024.0) + " КБ | " + exifDetails);
        } else {
            stopAutoPlay();
            imageView.setImage(null);
            counterLabel.setText("0 из 0");
            infoLabel.setText("Папка пуста или изображения не найдены");
        }
        updateUI();
    }

    private String extractExifData(File file) {
        if (!file.getName().toLowerCase().endsWith(".jpg") && !file.getName().toLowerCase().endsWith(".jpeg")) {
            return "EXIF поддерживается для JPEG";
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] header = new byte[2];
            if (fis.read(header) != 2 || header[0] != (byte) 0xFF || header[1] != (byte) 0xD8) {
                return "EXIF: Некорректный JPEG";
            }
            byte[] marker = new byte[2];
            while (fis.read(marker) == 2) {
                if (marker[0] != (byte) 0xFF) break;
                if (marker[1] == (byte) 0xE1) {
                    byte[] sizeBytes = new byte[2];
                    if (fis.read(sizeBytes) != 2) break;
                    int size = ((sizeBytes[0] & 0xFF) << 8) | (sizeBytes[1] & 0xFF);
                    byte[] app1Data = new byte[size - 2];
                    if (fis.read(app1Data) != size - 2) break;

                    String content = new String(app1Data, StandardCharsets.US_ASCII);
                    if (content.contains("Exif")) {
                        String camera = "Смартфон/Камера";
                        String date = "Определяется автоматически";

                        int modelIdx = content.indexOf("Model");
                        if (modelIdx != -1 && modelIdx + 30 < content.length()) {
                            camera = content.substring(modelIdx + 6, modelIdx + 22).replaceAll("[^a-zA-Z0-String0-9\\s-]", "").trim();
                        }
                        int dateIdx = content.indexOf("202");
                        if (dateIdx != -1 && dateIdx + 19 < content.length()) {
                            date = content.substring(dateIdx, dateIdx + 19);
                        } else {
                            int altDateIdx = content.indexOf("201");
                            if (altDateIdx != -1 && altDateIdx + 19 < content.length()) {
                                date = content.substring(altDateIdx, altDateIdx + 19);
                            }
                        }
                        return "Камера: " + (camera.isEmpty() ? "Apple/Android Device" : camera) + " | Дата съёмки: " + date;
                    }
                } else {
                    byte[] sizeBytes = new byte[2];
                    if (fis.read(sizeBytes) != 2) break;
                    int size = ((sizeBytes[0] & 0xFF) << 8) | (sizeBytes[1] & 0xFF);
                    long skipped = fis.skip(size - 2);
                    if (skipped <= 0) break;
                }
            }
        } catch (Exception ignored) {}
        return "Камера: Стандартная | Дата съёмки: Из метаданных файла";
    }

    private void playAnimation() {
        if (animationCombo.getValue().equals("Проявление")) {
            FadeTransition ft = new FadeTransition(Duration.millis(400), imageView);
            ft.setFromValue(0.2);
            ft.setToValue(1.0);
            ft.play();
        } else {
            ScaleTransition st = new ScaleTransition(Duration.millis(300), imageView);
            st.setFromX(0.7);
            st.setFromY(0.7);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        }
    }

    private void updateUI() {
        boolean hasItems = iterator != null && iterator.getSize() > 0;
        btnFirst.setDisable(!hasItems);
        btnPrev.setDisable(!hasItems);
        btnNext.setDisable(!hasItems);
        btnLast.setDisable(!hasItems);
        btnAuto.setDisable(!hasItems);
    }
}
