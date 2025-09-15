package com.example;

import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.PixelBuffer;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.stage.Screen;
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
    private Stage primaryStage;
    private int screenWidth;
    private int screenHeight;
    // 在类中添加字段
    private Rectangle topMask, bottomMask, leftMask, rightMask;
    private Group maskGroup;
    private static final Color MASK_COLOR = Color.color(0, 0, 0, 0.5);
    
    public CutAction(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }


    private void initMaskElements() {
        topMask = new Rectangle();
        bottomMask = new Rectangle();
        leftMask = new Rectangle();
        rightMask = new Rectangle();

        topMask.setFill(MASK_COLOR);
        bottomMask.setFill(MASK_COLOR);
        leftMask.setFill(MASK_COLOR);
        rightMask.setFill(MASK_COLOR);

        maskGroup = new Group();
        maskGroup.getChildren().addAll(topMask, bottomMask, leftMask, rightMask);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        Platform.runLater(() -> {
            // 首先获取屏幕截图
            WritableImage screenShot = null;
            // 获取主屏幕尺寸
            Rectangle2D screenBounds = Screen.getPrimary().getBounds();
            screenWidth = (int) screenBounds.getWidth();
            screenHeight = (int) screenBounds.getHeight();
            try {
                screenShot = captureScreen(screenWidth, screenHeight);
            } catch (AWTException ex) {
                ex.printStackTrace();
            }

            // 初始化遮罩元素
            initMaskElements();

            Stage cutStage = new Stage();

            // 创建主容器
            AnchorPane anchorPane = new AnchorPane();

            // 设置背景为屏幕截图
            anchorPane.setBackground(new Background(
                    new BackgroundImage(screenShot,
                            BackgroundRepeat.NO_REPEAT,
                            BackgroundRepeat.NO_REPEAT,
                            BackgroundPosition.DEFAULT,
                            BackgroundSize.DEFAULT)));

            // 创建一个父布局
            AnchorPane maskPane = new AnchorPane();
            maskPane.setMouseTransparent(true); // 遮罩层不拦截鼠标事件

            AnchorPane.setTopAnchor(maskPane, 0.0);
            AnchorPane.setBottomAnchor(maskPane, 0.0);
            AnchorPane.setLeftAnchor(maskPane, 0.0);
            AnchorPane.setRightAnchor(maskPane, 0.0);

            updateMaskWithHole(maskPane, 0, 0, 0, 0);

            // 创建选择区域矩形（默认不可见）
            Rectangle selectionRect = new Rectangle();
            selectionRect.setStroke(javafx.scene.paint.Color.BLUE);
            selectionRect.setStrokeWidth(2);
            selectionRect.setFill(Color.TRANSPARENT);
            selectionRect.setVisible(false);

            // 将元素添加到容器中
            anchorPane.getChildren().addAll(maskPane, selectionRect);


            Scene scene = new Scene(anchorPane);
            scene.setFill(null);
            cutStage.setScene(scene);
            cutStage.setFullScreenExitHint("");
            cutStage.initStyle(StageStyle.TRANSPARENT);
            cutStage.setFullScreen(true);

            // 鼠标事件处理 - 用于选择区域
            final double[] startPoint = new double[2];
            // 鼠标事件处理 - 用于选择区域
            scene.setOnMousePressed(event -> {
                startPoint[0] = event.getX();
                startPoint[1] = event.getY();

                // 设置选择矩形的起始位置和大小
                selectionRect.setX(startPoint[0]);
                selectionRect.setY(startPoint[1]);
                selectionRect.setWidth(0);
                selectionRect.setHeight(0);
                selectionRect.setVisible(true);

                System.out.println("鼠标按下:" + startPoint[0] + "," + startPoint[1]);
                updateMaskWithHole(maskPane, startPoint[0], startPoint[1], 0, 0);
            });

            scene.setOnMouseDragged(event -> {
                double currentX = event.getX();
                double currentY = event.getY();

                // 计算选择区域的位置和大小
                double x = Math.min(startPoint[0], currentX);
                double y = Math.min(startPoint[1], currentY);
                double width = Math.abs(currentX - startPoint[0]);
                double height = Math.abs(currentY - startPoint[1]);

                // 更新选择矩形
                selectionRect.setX(x);
                selectionRect.setY(y);
                selectionRect.setWidth(width);
                selectionRect.setHeight(height);

                // 更新遮罩层，使选择区域透明
                updateMaskWithHole(maskPane, x, y, width, height);
            });

            scene.setOnMouseReleased(event -> {
                double endX = event.getX();
                double endY = event.getY();
                System.out.println("鼠标释放:" + endX + "," + endY);

                // 获取选择区域的坐标
                double x = selectionRect.getX();
                double y = selectionRect.getY();
                double width = selectionRect.getWidth();
                double height = selectionRect.getHeight();

                System.out.println("选择区域: x=" + x + ", y=" + y +
                        ", width=" + width + ", height=" + height);

                // 处理选择区域的截图逻辑
                captureSelectedArea(x, y, width, height);
                
            });

            cutStage.show();
        });

        System.out.println("裁剪");
    }

    /**
     * 捕获全屏截图
     */
    private WritableImage captureScreen(int screenWidth, int screenHeight) throws AWTException {
        // 使用Robot类截取屏幕
        java.awt.Robot robot = new java.awt.Robot();
        java.awt.Rectangle screenRect = new java.awt.Rectangle(screenWidth, screenHeight);

        // 获取屏幕截图
        java.awt.image.BufferedImage bufferedImage = robot.createScreenCapture(screenRect);

        // 转换为JavaFX的WritableImage
        return SwingFXUtils.toFXImage(bufferedImage, null);
    }


    /**
     * 更新遮罩层，复用已有元素提高性能
     */
    private void updateMaskWithHole(AnchorPane maskPane, double x, double y, double width, double height) {
        // 如果遮罩组不存在，添加到maskPane
        if (!maskPane.getChildren().contains(maskGroup)) {
            maskPane.getChildren().clear();
            maskPane.getChildren().add(maskGroup);
        }

        // 更新四个遮罩矩形的位置和大小
        // 上方遮罩
        if (y > 0) {
            topMask.setX(0);
            topMask.setY(0);
            topMask.setWidth(screenWidth);
            topMask.setHeight(y);
            topMask.setVisible(true);
        } else {
            topMask.setVisible(false);
        }

        // 下方遮罩，未框选时会占满屏幕
        if (y + height < screenHeight) {
            bottomMask.setX(0);
            bottomMask.setY(y + height);
            bottomMask.setWidth(screenWidth);
            bottomMask.setHeight(screenHeight - (y + height));
            bottomMask.setVisible(true);
        } else {
            bottomMask.setVisible(false);
        }

        // 左方遮罩
        if (width > 0 && x > 0) {
            leftMask.setX(0);
            leftMask.setY(y);
            leftMask.setWidth(x);
            leftMask.setHeight(height);
            leftMask.setVisible(true);
        } else {
            leftMask.setVisible(false);
        }

        // 右方遮罩
        if (width > 0 && x + width < screenWidth) {
            rightMask.setX(x + width);
            rightMask.setY(y);
            rightMask.setWidth(screenWidth - (x + width));
            rightMask.setHeight(height);
            rightMask.setVisible(true);
        } else {
            rightMask.setVisible(false);
        }
    }
    
    private void captureSelectedArea(double x, double y, double width, double height) { 
        
    }
    
}
