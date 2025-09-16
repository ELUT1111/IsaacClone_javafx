package com.example.isaacclone;

import com.example.isaacclone.ui.SplashScreenController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class IsaacGame extends Application {
    @Override
    public void start(Stage stage) throws IOException {

        // 加载游戏主界面
        FXMLLoader fxmlLoader = new FXMLLoader(IsaacGame.class.getResource("splash-screen.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), GameController.sceneWidth, GameController.sceneHeight);


        // 获取控制器并设置舞台引用
        SplashScreenController controller = fxmlLoader.getController();
        controller.setStage(stage);

        // 配置舞台
        stage.setTitle("以撒的结合 复刻版");
        stage.setScene(scene);
        stage.getIcons().add(GameController.icon);
        stage.setResizable(false); // 游戏窗口不可调整大小
        stage.show();
    }

    public static void main(String[] args) {
        launch(); // 启动JavaFX应用
    }


}
