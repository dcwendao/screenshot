package com.example;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * <p>裁剪实现</p>
 *
 * @author dc
 * @date 2025-09-05
 **/
public class CutAction implements ActionListener {
    Stage primaryStage;
    
    public CutAction(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Platform.runLater(() -> {
            Stage cutStage = new Stage();
            //锚点布局采用半透明
            AnchorPane anchorPane = new AnchorPane();
            anchorPane.setStyle("-fx-background-color: #85858522");
            //场景设置白色全透明
            Scene scene = new Scene(anchorPane);
            scene.setFill(Paint.valueOf("#ffffff00"));
            cutStage.setScene(scene);
            //清楚全屏中间提示文字
            cutStage.setFullScreenExitHint("");
            cutStage.initStyle(StageStyle.TRANSPARENT);
            cutStage.setFullScreen(true);
            cutStage.show();
        });
        
        System.out.println("裁剪");
    }
}
