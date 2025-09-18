package com.example;

import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.paint.Color;
import javafx.scene.robot.Robot;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.awt.AWTException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * <p>裁剪实现</p>
 *
 * @author dc
 * @date 2025-09-05
 **/
public class CutAction implements ActionListener {
    private final PaneManager paneManager;
    private final Stage primaryStage;

    private WritableImage fullScreenShot;

    /**
     * 截图逻辑
     *
     * @param primaryStage 主窗口
     * @param paneManager  窗体管理器
     */
    public CutAction(Stage primaryStage, PaneManager paneManager) {
        this.primaryStage = primaryStage;
        this.paneManager = paneManager;
    }

    /**
     * 捕获全屏截图，必须被javafx线程执行
     * scene.screenshot只会抓取窗口截图，所以这里用javafx的robot获取全屏截图
     */
    private WritableImage captureScreen() throws AWTException {
        // 使用Robot类截取屏幕
        Robot robot = new Robot();
        return robot.getScreenCapture(null, 0, 0, CaptureProperty.screenWidth, CaptureProperty.screenHeight);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        Platform.runLater(() -> {
            // 首先获取屏幕截图
            try {
                fullScreenShot = captureScreen();
            } catch (AWTException ex) {
                ex.printStackTrace();
            }

            // 设置背景为屏幕截图
            paneManager.getRootPane().setBackground(new Background(
                    new BackgroundImage(fullScreenShot,
                            BackgroundRepeat.NO_REPEAT,
                            BackgroundRepeat.NO_REPEAT,
                            BackgroundPosition.DEFAULT,
                            BackgroundSize.DEFAULT)));
            // 显示一个全屏遮罩
            paneManager.getMaskManager().updateMaskWithHole(0, 0, 0, 0);
            paneManager.getToolbarManager().setFullScreenShot(fullScreenShot);
            paneManager.getCaptureStage().show();
            // 让蒙层获得焦点，可尽量避免被任务栏遮蔽
            paneManager.getMaskManager().getMaskPane().requestFocus();
        });
    }
    
}
