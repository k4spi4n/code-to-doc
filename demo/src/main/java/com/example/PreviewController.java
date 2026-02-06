package com.example;

import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public class PreviewController {

    @FXML
    private TextArea previewTextArea;

    private List<File> filesToConvert;
    private String format;

    public void initData(List<File> files, String format) {
        this.filesToConvert = files;
        this.format = format;
        generatePreview();
    }

    private void generatePreview() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < filesToConvert.size(); i++) {
            File file = filesToConvert.get(i);
            sb.append("=== ").append(i + 1).append(". ").append(file.getName()).append(" ===\n\n");
            
            try {
                String content = Files.readString(file.toPath());
                sb.append(content).append("\n\n");
            } catch (IOException e) {
                sb.append("[Error reading file content]\n\n");
            }
            
            if (i < filesToConvert.size() - 1) {
                sb.append("--------------------------------------------------\n\n");
            }
        }
        previewTextArea.setText(sb.toString());
    }

    @FXML
    void saveDocument(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Output File");
        
        File initialDir = new File(ConfigManager.getDefaultOutputPath());
        if (initialDir.exists() && initialDir.isDirectory()) {
            fileChooser.setInitialDirectory(initialDir);
        }

        if ("DOCX".equals(format)) {
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Word Document", "*.docx"));
            fileChooser.setInitialFileName("output.docx");
        } else {
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Document", "*.pdf"));
            fileChooser.setInitialFileName("output.pdf");
        }

        Stage stage = (Stage) previewTextArea.getScene().getWindow();
        File outputFile = fileChooser.showSaveDialog(stage);

        if (outputFile != null) {
            try {
                if ("DOCX".equals(format)) {
                    DocConverter.createDocx(filesToConvert, outputFile);
                } else {
                    DocConverter.createPdf(filesToConvert, outputFile);
                }
                // Close preview window on success
                stage.close();
            } catch (Exception e) {
                e.printStackTrace();
                // Optionally show alert
            }
        }
    }
}
