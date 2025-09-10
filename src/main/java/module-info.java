module com.example.isaacclone {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    
    exports com.example.isaacclone;
    
    opens com.example.isaacclone to javafx.fxml;
}