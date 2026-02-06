package com.example;

import java.util.prefs.Preferences;

public class ConfigManager {
    private static final String DEFAULT_INPUT_PATH = "default_input_path";
    private static final String DEFAULT_OUTPUT_PATH = "default_output_path";
    
    private static final Preferences prefs = Preferences.userNodeForPackage(ConfigManager.class);

    public static String getDefaultInputPath() {
        return prefs.get(DEFAULT_INPUT_PATH, System.getProperty("user.home"));
    }

    public static void setDefaultInputPath(String path) {
        prefs.put(DEFAULT_INPUT_PATH, path);
    }

    public static String getDefaultOutputPath() {
        return prefs.get(DEFAULT_OUTPUT_PATH, System.getProperty("user.home"));
    }

    public static void setDefaultOutputPath(String path) {
        prefs.put(DEFAULT_OUTPUT_PATH, path);
    }
}
