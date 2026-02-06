package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;

public class SettingsController {

    @FXML
    private TextField inputPathField;

    @FXML
    private TextField outputPathField;

    @FXML
    public void initialize() {
        inputPathField.setText(ConfigManager.getDefaultInputPath());
        outputPathField.setText(ConfigManager.getDefaultOutputPath());
    }

    @FXML
    void browseInput(ActionEvent event) {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Default Input Directory");
        File initialDir = new File(inputPathField.getText());
        if (initialDir.exists() && initialDir.isDirectory()) {
            directoryChooser.setInitialDirectory(initialDir);
        }
        File selectedDirectory = directoryChooser.showDialog(inputPathField.getScene().getWindow());
        if (selectedDirectory != null) {
            inputPathField.setText(selectedDirectory.getAbsolutePath());
        }
    }

    @FXML
    void browseOutput(ActionEvent event) {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Default Output Directory");
        File initialDir = new File(outputPathField.getText());
        if (initialDir.exists() && initialDir.isDirectory()) {
            directoryChooser.setInitialDirectory(initialDir);
        }
        File selectedDirectory = directoryChooser.showDialog(outputPathField.getScene().getWindow());
        if (selectedDirectory != null) {
            outputPathField.setText(selectedDirectory.getAbsolutePath());
        }
    }

    @FXML
    void saveSettings(ActionEvent event) {
        ConfigManager.setDefaultInputPath(inputPathField.getText());
        ConfigManager.setDefaultOutputPath(outputPathField.getText());
        ((Stage) inputPathField.getScene().getWindow()).close();
    }

    @FXML
    void cancel(ActionEvent event) {
        ((Stage) inputPathField.getScene().getWindow()).close();
    }
}
