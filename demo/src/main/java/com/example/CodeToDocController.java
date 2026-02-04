package com.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class CodeToDocController {

    @FXML
    private ListView<String> fileListView;

    @FXML
    private TextArea previewTextArea;

    @FXML
    private ComboBox<String> formatComboBox;

    @FXML
    private Label statusLabel;

    private final ObservableList<File> fileList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        fileListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        formatComboBox.setItems(FXCollections.observableArrayList("DOCX", "PDF"));
        formatComboBox.getSelectionModel().selectFirst();

        // Add selection listener for preview
        fileListView.getSelectionModel().selectedIndexProperty().addListener((observable, oldValue, newValue) -> {
            updatePreview(newValue.intValue());
        });
    }

    private void updatePreview(int index) {
        if (index >= 0 && index < fileList.size()) {
            File selectedFile = fileList.get(index);
            try {
                String content = java.nio.file.Files.readString(selectedFile.toPath(), java.nio.charset.StandardCharsets.UTF_8);
                previewTextArea.setText(content);
            } catch (Exception e) {
                previewTextArea.setText("Error reading file: " + e.getMessage());
            }
        } else {
            previewTextArea.clear();
        }
    }

    @FXML
    void addFiles(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Code Files");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Code Files", "*.java", "*.py", "*.js", "*.cpp", "*.c", "*.h", "*.txt"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        Stage stage = (Stage) fileListView.getScene().getWindow();
        List<File> selectedFiles = fileChooser.showOpenMultipleDialog(stage);

        if (selectedFiles != null) {
            for (File file : selectedFiles) {
                if (!fileList.contains(file)) {
                    fileList.add(file);
                    fileListView.getItems().add(file.getName() + " (" + file.getPath() + ")");
                }
            }
            statusLabel.setText("Added " + selectedFiles.size() + " files.");
        }
    }

    @FXML
    void clearAll(ActionEvent event) {
        fileList.clear();
        fileListView.getItems().clear();
        previewTextArea.clear();
        statusLabel.setText("All files cleared.");
    }

    @FXML
    void showPreviewWindow(ActionEvent event) {
        if (fileList.isEmpty()) {
            statusLabel.setText("No files to convert!");
            return;
        }

        String format = formatComboBox.getSelectionModel().getSelectedItem();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("preview-window.fxml"));
            Parent root = loader.load();

            PreviewController controller = loader.getController();
            controller.initData(fileList, format);

            Stage stage = new Stage();
            stage.setTitle("Document Preview - " + format);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(fileListView.getScene().getWindow());
            stage.show();
            
            statusLabel.setText("Preview window opened.");

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error opening preview: " + e.getMessage());
        }
    }

    @FXML
    void removeSelected(ActionEvent event) {
        List<Integer> selectedIndices = fileListView.getSelectionModel().getSelectedIndices();
        if (selectedIndices.isEmpty()) return;

        // Remove from end to start to avoid index shifting issues
        for (int i = selectedIndices.size() - 1; i >= 0; i--) {
            int index = selectedIndices.get(i);
            fileList.remove(index);
            fileListView.getItems().remove(index);
        }
        statusLabel.setText("Removed selected files.");
    }
}