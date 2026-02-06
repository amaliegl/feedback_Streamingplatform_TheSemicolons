module com.example.feedback_streamingplatform_thesemicolons {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.feedback_streamingplatform_thesemicolons to javafx.fxml;
    exports com.example.feedback_streamingplatform_thesemicolons;
    exports com.example.feedback_streamingplatform_thesemicolons.ui;
    opens com.example.feedback_streamingplatform_thesemicolons.ui to javafx.fxml;
}