module com.example.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.apache.poi.ooxml;
    requires org.apache.poi.poi;
    requires org.apache.pdfbox;
    requires java.logging;
    requires java.desktop;
    requires org.apache.poi.ooxml.schemas; 
    requires org.apache.xmlbeans;
    requires org.apache.commons.io;
    requires java.prefs;

    opens com.example to javafx.fxml;
    exports com.example;
}
