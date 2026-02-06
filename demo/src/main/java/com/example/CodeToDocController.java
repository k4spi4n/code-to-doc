package com.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextArea;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.Node;
import javafx.scene.control.ListCell;
import javafx.util.Callback;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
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

    @FXML
    private Button moveUpButton;

    @FXML
    private Button moveDownButton;

    private final ObservableList<File> fileList = FXCollections.observableArrayList();

    private void refreshListView() {
        fileListView.getItems().clear();
        for (int i = 0; i < fileList.size(); i++) {
            File file = fileList.get(i);
            fileListView.getItems().add((i + 1) + ". " + file.getName() + " (" + file.getPath() + ")");
        }
    }

    @FXML
    public void initialize() {
        fileListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        formatComboBox.setItems(FXCollections.observableArrayList("DOCX", "PDF"));
        formatComboBox.getSelectionModel().selectFirst();
        
        moveUpButton.setDisable(true);
        moveDownButton.setDisable(true);

        // Add selection listener for preview and button states
        fileListView.getSelectionModel().selectedIndexProperty().addListener((observable, oldValue, newValue) -> {
            int index = newValue.intValue();
            updatePreview(index);
            updateButtonStates(index);
        });

        // Drag and drop to reorder
        fileListView.setCellFactory(lv -> {
            ListCell<String> cell = new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(item);
                }
            };

            cell.setOnDragDetected(event -> {
                if (!cell.isEmpty()) {
                    Dragboard db = cell.startDragAndDrop(TransferMode.MOVE);
                    ClipboardContent cc = new ClipboardContent();
                    cc.putString(String.valueOf(cell.getIndex()));
                    db.setContent(cc);
                    event.consume();
                }
            });

            cell.setOnDragOver(event -> {
                if (event.getGestureSource() != cell && event.getDragboard().hasString()) {
                    event.acceptTransferModes(TransferMode.MOVE);
                }
                event.consume();
            });

            cell.setOnDragDropped(event -> {
                Dragboard db = event.getDragboard();
                if (db.hasString()) {
                    int draggedIndex = Integer.parseInt(db.getString());
                    int targetIndex = cell.getIndex();

                    if (draggedIndex != targetIndex && targetIndex < fileList.size()) {
                        File draggedFile = fileList.remove(draggedIndex);
                        fileList.add(targetIndex, draggedFile);
                        refreshListView();
                        fileListView.getSelectionModel().select(targetIndex);
                    }
                    event.setDropCompleted(true);
                } else {
                    event.setDropCompleted(false);
                }
                event.consume();
            });

            return cell;
        });

        // Drag and drop support for adding files
        fileListView.setOnDragOver(event -> {
            if (event.getGestureSource() != fileListView && event.getDragboard().hasFiles()) {
                event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
            }
            event.consume();
        });

        fileListView.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasFiles()) {
                handleAddedFiles(db.getFiles());
                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });

        // Click on empty space to add files
        fileListView.setOnMouseClicked(event -> {
            Node node = event.getPickResult().getIntersectedNode();
            boolean isCell = false;
            while (node != null && node != fileListView) {
                if (node instanceof ListCell) {
                    isCell = true;
                    break;
                }
                node = node.getParent();
            }
            if (!isCell && (event.getClickCount() == 1 || event.getClickCount() == 2)) {
                addFiles(null);
            }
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
        
        File initialDir = new File(ConfigManager.getDefaultInputPath());
        if (initialDir.exists() && initialDir.isDirectory()) {
            fileChooser.setInitialDirectory(initialDir);
        }

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Code Files", "*.java", "*.py", "*.js", "*.cpp", "*.c", "*.h", "*.txt"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        Stage stage = (Stage) fileListView.getScene().getWindow();
        List<File> selectedFiles = fileChooser.showOpenMultipleDialog(stage);
        handleAddedFiles(selectedFiles);
    }

    @FXML
    void showSettings(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("settings-window.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Settings");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(fileListView.getScene().getWindow());
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error opening settings: " + e.getMessage());
        }
    }

    private void handleAddedFiles(List<File> files) {
        if (files != null) {
            int initialCount = fileList.size();
            for (File file : files) {
                if (!fileList.contains(file)) {
                    fileList.add(file);
                }
            }
            int added = fileList.size() - initialCount;
            if (added > 0) {
                refreshListView();
                statusLabel.setText("Added " + added + " files.");
                updateButtonStates(fileListView.getSelectionModel().getSelectedIndex());
            }
        }
    }

    @FXML
    void clearAll(ActionEvent event) {
        fileList.clear();
        refreshListView();
        previewTextArea.clear();
        statusLabel.setText("All files cleared.");
        updateButtonStates(-1);
    }

    private void updateButtonStates(int index) {
        moveUpButton.setDisable(index <= 0);
        moveDownButton.setDisable(index < 0 || index >= fileList.size() - 1);
    }

    @FXML
    void moveUp(ActionEvent event) {
        int index = fileListView.getSelectionModel().getSelectedIndex();
        if (index > 0) {
            File file = fileList.remove(index);
            fileList.add(index - 1, file);
            refreshListView();
            fileListView.getSelectionModel().select(index - 1);
        }
    }

    @FXML
    void moveDown(ActionEvent event) {
        int index = fileListView.getSelectionModel().getSelectedIndex();
        if (index >= 0 && index < fileList.size() - 1) {
            File file = fileList.remove(index);
            fileList.add(index + 1, file);
            refreshListView();
            fileListView.getSelectionModel().select(index + 1);
        }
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
        int selectedIndex = fileListView.getSelectionModel().getSelectedIndex();
        if (selectedIndex < 0) return;

        fileList.remove(selectedIndex);
        refreshListView();
        statusLabel.setText("Removed selected file.");
        updateButtonStates(fileListView.getSelectionModel().getSelectedIndex());
    }
}