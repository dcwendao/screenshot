package com.example;

import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;

/**
 * <p>提示工具</p>
 *
 * @author dc
 * @date 2025-09-16
 **/
public class ToolbarManager {
    private final Stage primaryStage;
    private Rectangle selectionRect;
    private WritableImage fullScreenShot;
    private final AnchorPane parent;

    // 在类中添加工具栏字段
    
    private final HBox toolbar;
    private Button confirmButton;
    private Button cancelButton;
    private Button saveButton;
    private Button moreButton;

    public ToolbarManager(Stage primaryStage, Rectangle selectionRect, AnchorPane parent) {
        this.primaryStage = primaryStage;
        this.selectionRect = selectionRect;
        this.parent = parent;
        toolbar = createToolbar();
    }
    
    public void setFullScreenShot(WritableImage fullScreenShot) {
        this.fullScreenShot = fullScreenShot;
    }

    /**
     * 创建工具栏方法
     */
    private HBox createToolbar() {
        HBox toolbar = new HBox(10);
        toolbar.setStyle("-fx-background-color: rgba(0, 0, 0, 0.8); -fx-padding: 10px; -fx-background-radius: 5px;");

        confirmButton = new Button("确认");
        cancelButton = new Button("取消");
        saveButton = new Button("保存");
        moreButton = new Button("截长图");
        
        

        // 设置按钮样式
        String buttonStyle = "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 5px 15px;";
        confirmButton.setStyle(buttonStyle);
        cancelButton.setStyle(buttonStyle.replace("#4CAF50", "#f44336"));
        saveButton.setStyle(buttonStyle.replace("#4CAF50", "#2196F3"));

        toolbar.getChildren().addAll(moreButton, saveButton, cancelButton, confirmButton);
        toolbar.setVisible(false); // 初始隐藏

        return toolbar;
    }
    
    public HBox getToolbar() {
        return toolbar;
    }

    /**
     * 显示工具栏
     */
    public void showToolbar(double x, double y, double width, double height) {
        // 计算工具栏位置（放在选择区域下方居中）
        double toolbarX = x + (width - 150) / 2; // 假设工具栏宽度约150px
        double toolbarY = y + height + 10;       // 在选择区域下方10px

        // 确保工具栏不会超出屏幕边界
        if (toolbarX < 10) {
            toolbarX = 10;
        }
        if (toolbarX + 150 > CaptureProperty.screenWidth) {
            toolbarX = CaptureProperty.screenWidth - 160;
        }
        // toolbar的高度大约为50px
        if (toolbarY + 50 > CaptureProperty.screenHeight) {
            toolbarY = toolbarY - 60; // 放在空洞底部如果下方空间不够
        }

        // 设置工具栏位置
        AnchorPane.setLeftAnchor(toolbar, toolbarX);
        AnchorPane.setTopAnchor(toolbar, toolbarY);

        // 显示工具栏
        toolbar.setVisible(true);
        

        // 绑定按钮事件
        bindToolbarEvents(x, y, width, height, parent);
    }

    private void bindToolbarEvents(double x, double y, double width, double height, AnchorPane parent) {
        confirmButton.setOnAction(e -> {
//            captureSelectedArea(x, y, width, height);
            closeCurrentWindow();
        });

        cancelButton.setOnAction(e -> {
            closeCurrentWindow();
        });

        saveButton.setOnAction(e -> {
            saveSelectedArea(fullScreenShot, x, y, width, height);
            closeCurrentWindow();
        });
        
        moreButton.setOnAction(e -> { 
        });
    }
    
    private void saveSelectedArea(WritableImage fullScreenShot, double x, double y, double width, double height) {
        try {
            // 裁剪选择区域
            WritableImage selectedArea = new WritableImage((int)width, (int)height);
            PixelReader reader = fullScreenShot.getPixelReader();
            PixelWriter writer = selectedArea.getPixelWriter();

            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    Color color = reader.getColor((int)x + i, (int)y + j);
                    writer.setColor(i, j, color);
                }
            }

            // 保存到文件
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("保存截图");
            fileChooser.setInitialFileName("screenshot" + System.currentTimeMillis() + ".png");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("PNG Files", "*.png"));

            File file = fileChooser.showSaveDialog(primaryStage);
            if (file != null) {
                java.awt.image.BufferedImage bufferedImage = SwingFXUtils.fromFXImage(selectedArea, null);
                javax.imageio.ImageIO.write(bufferedImage, "png", file);
                System.out.println("截图已保存到: " + file.getAbsolutePath());
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * 清除选择区域和工具栏
     */
    public void clearArea() {
        selectionRect.setVisible(false);
        selectionRect.setWidth(0);
        selectionRect.setHeight(0);

        toolbar.setVisible(false);
    }
    
    /**
     * 通用的关闭当前窗口方法
     */
    public void closeCurrentWindow() {
        clearArea();
        
        Stage cutStage = (Stage) parent.getScene().getWindow();
        if (cutStage != null) {
            cutStage.close();
        }
        App.onCaptureFinished();
    }

}
