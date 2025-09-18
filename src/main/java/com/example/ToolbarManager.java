package com.example;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

/**
 * <p>提示工具</p>
 *
 * @author dc
 * @date 2025-09-16
 **/
public class ToolbarManager {
    private final Stage captureStage;
    private final Rectangle selectionRect;
    private final AnchorPane root;
    private WritableImage fullScreenShot;

    // 在类中添加工具栏字段
    
    private final HBox toolbar;
    private Button confirmButton;
    private Button cancelButton;
    private Button saveButton;
    private Button moreButton;

    public ToolbarManager(Stage captureStage, Rectangle selectionRect, AnchorPane root) {
        this.captureStage = captureStage;
        this.selectionRect = selectionRect;
        this.root = root;
        toolbar = createToolbar();
    }
    /**
     * 更新全屏截图，用于toolbar后续处理
     */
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
        moreButton.setStyle(buttonStyle.replace("#4CAF50", "#9c27b0"));
        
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
        bindToolbarEvents(x, y, width, height, root);
    }

    private void bindToolbarEvents(double x, double y, double width, double height, AnchorPane root) {
        confirmButton.setOnAction(e -> {
            copySelectedArea(x, y, width, height);
            closeCurrentWindow();
        });

        cancelButton.setOnAction(e -> {
            closeCurrentWindow();
        });

        saveButton.setOnAction(e -> {
            saveSelectedArea(x, y, width, height);
            closeCurrentWindow();
        });
        
        moreButton.setOnAction(e -> { 
            scrollingSelectedArea(x, y, width, height);
        });
    }
    /**
     * 截取选择区域
     * @param x 选择区域左下角坐标的x坐标
     * @param y 选择区域左下角坐标的y坐标
     * @param width 选择区域的宽度
     * @param height 选择区域高度
     */
    private WritableImage getSelectedArea(double x, double y, double width, double height) {
        WritableImage selectedArea = new WritableImage((int)width, (int)height);
        PixelReader reader = fullScreenShot.getPixelReader();
        PixelWriter writer = selectedArea.getPixelWriter();

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                Color color = reader.getColor((int)x + i, (int)y + j);
                writer.setColor(i, j, color);
            }
        }
        return selectedArea;
    }

    /**
     * 复制选择区域
     * @param x 选择区域左下角坐标的x坐标
     * @param y 选择区域左下角坐标的y坐标
     * @param width 选择区域的宽度
     * @param height 选择区域的高度
     */
    private void copySelectedArea(double x, double y, double width, double height) {
        WritableImage selectedArea = getSelectedArea(x, y, width, height);
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putImage(selectedArea);
        clipboard.setContent(content);
    }

    /**
     * 保存选择区域
     * @param x 选择区域左下角坐标的x坐标
     * @param y 选择区域左下角坐标的y坐标
     * @param width 选择区域的宽度
     * @param height 选择区域的高度
     */
    private void saveSelectedArea(double x, double y, double width, double height) {
        try {

            // 保存到文件
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("保存截图");
            fileChooser.setInitialFileName("screenshot" + System.currentTimeMillis() + ".png");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("PNG Files", "*.png"));

            File file = fileChooser.showSaveDialog(captureStage);
            if (file != null) {
                java.awt.image.BufferedImage bufferedImage = SwingFXUtils.fromFXImage(getSelectedArea(x, y, width, height), null);
                javax.imageio.ImageIO.write(bufferedImage, "png", file);
                System.out.println("截图已保存到: " + file.getAbsolutePath());
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * 滚动选择区域
     * @param x 选择区域左下角坐标的x坐标
     * @param y 选择区域左下角坐标的y坐标
     * @param width 选择区域的宽度
     * @param height 选择区域的高度
     */
    private void scrollingSelectedArea (double x, double y, double width, double height) {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setLayoutX( x);
        scrollPane.setLayoutY(y);
        scrollPane.setPrefSize(width, height);
        scrollPane.setContent(selectionRect);
        scrollPane.setDisable( true);
        AnchorPane root = (AnchorPane) captureStage.getScene().getRoot();
        root.setBackground(null);
        root.getChildren().add(scrollPane);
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
        
        Stage cutStage = (Stage) root.getScene().getWindow();
        if (cutStage != null) {
            cutStage.close();
        }
        App.onCaptureFinished();
    }

}
