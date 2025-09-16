module com.example.isaacclone {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.desktop;

    exports com.example.isaacclone;
    opens com.example.isaacclone to javafx.fxml;
    exports com.example.isaacclone.animation;
    opens com.example.isaacclone.animation to javafx.fxml;
    exports com.example.isaacclone.ui;
    opens com.example.isaacclone.ui to javafx.fxml;
}