package com.example;

import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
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
    private final Stage primaryStage;
    private Stage captureStage;
    private final MaskManager maskManager;
    private final Rectangle selectionRect;
    private final ToolbarManager toolbarManager;
    private final AnchorPane anchorPane;

    private WritableImage fullScreenShot;

    /**
     * 构造窗口基本结构
     * <pre>
     * captureStage: scene: anchorPane（根布局，背景图）---->selectionRect（选择空洞）
     *                       /        \
     *                      /          \
     *           toolbar（工具栏）       maskPane（遮罩）
     * </pre>
     */
    public CutAction(Stage primaryStage) {
        this.primaryStage = primaryStage;
        captureStage = new Stage();
        // 创建父布局，锚点定位，类似于css中的绝对定位
        anchorPane = new AnchorPane();
        maskManager = new MaskManager();
        selectionRect = new Rectangle();
        toolbarManager = new ToolbarManager(captureStage, selectionRect, anchorPane);
        // 将元素添加到父布局中，父布局之间可层层嵌套（继承了Parent的Node即为父布局，未继承则为子节点无法嵌套其它元素）
        anchorPane.getChildren().addAll(maskManager.getMaskPane(), selectionRect, toolbarManager.getToolbar());
        init();
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }
    public MaskManager getMaskManager() {
        return maskManager;
    }
    public Rectangle getSelectionRect() {
        return selectionRect;
    }
    public WritableImage getFullScreenShot() {
        return fullScreenShot;
    }
    public AnchorPane getAnchorPane() {
        return anchorPane;
    }
    public ToolbarManager getToolbarManager() {
        return toolbarManager;
    }
    
    
    private void init() {
        Platform.runLater(() -> {
            // 设置选择区域矩形（默认不可见）
            selectionRect.setStroke(Color.SKYBLUE); // 设置边框颜色
            selectionRect.setStrokeWidth(2); // 设置边框宽度
            selectionRect.setFill(Color.TRANSPARENT); // 设置填充颜色
            selectionRect.setVisible(false);
            
            Scene scene = new Scene(anchorPane);
            scene.setFill(null);
            // 固定窗口状态，防止发生偏移
            captureStage.initOwner(primaryStage);
            captureStage.setX(0);
            captureStage.setY(0);
            captureStage.setWidth(CaptureProperty.screenWidth);
            captureStage.setHeight(CaptureProperty.screenHeight);
            captureStage.setResizable(false);

            captureStage.setIconified(false);
            captureStage.setScene(scene);
            // 设置全屏时的退出提示词
            captureStage.setFullScreenExitHint("");
            // 用于设置窗口样式为透明，使得窗口背景透明，常用于实现自定义窗口外观或全屏截图选择区域时避免窗口边框干扰。
            captureStage.initStyle(StageStyle.TRANSPARENT);
            captureStage.setFullScreen(true);
            captureStage.setAlwaysOnTop(true);
            captureStage.setResizable(false);
            // 这个设置能保证第一次启动截屏时遮罩不被任务栏掩盖
            captureStage.setMaximized(true);
            captureStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);


            // 窗口关闭请求处理（用户点击关闭按钮或Alt+F4），
            // 如果因为未知原因出现任务图标，则禁止通过任务图标关闭截图窗口，通过任务图标关闭窗口不会更新isCaptureActive，导致后面无法触发截图功能
            captureStage.setOnCloseRequest(event -> {
                System.out.println("收到窗口关闭请求");
                // 可以在这里决定是否允许关闭
                 event.consume(); // 取消关闭操作
            });
            
            // 鼠标事件处理 - 用于选择区域
            final double[] startPoint = new double[2];
            // 鼠标事件处理 - 用于选择区域
            scene.setOnMousePressed(event -> {
                toolbarManager.clearArea();
                
                startPoint[0] = event.getX();
                startPoint[1] = event.getY();

                // 设置选择矩形的起始位置和大小
                selectionRect.setX(startPoint[0]);
                selectionRect.setY(startPoint[1]);
                selectionRect.setWidth(0);
                selectionRect.setHeight(0);
                selectionRect.setVisible(true);

                System.out.println("鼠标按下:" + startPoint[0] + "," + startPoint[1]);
                maskManager.updateMaskWithHole(startPoint[0], startPoint[1], 0, 0);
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
                maskManager.updateMaskWithHole(x, y, width, height);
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
                
                toolbarManager.showToolbar(x, y, width, height);
                
            });

            // 添加Esc键取消功能
            // scene监听Esc键有问题，必须要先鼠标点击才能触发，添加全局监听Esc键作为补充
            scene.setOnKeyPressed(event -> {
                if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                    System.out.println("ESC键按下");
                    // 关闭整个截图窗口
                    toolbarManager.closeCurrentWindow();
                }
            });
            
        });
    }

    /**
     * 捕获全屏截图
     * scene.screenshot只会抓取窗口截图，所以这里永robot获取全屏截图
     */
    private WritableImage captureScreen() throws AWTException {
        // 使用Robot类截取屏幕
        java.awt.Robot robot = new java.awt.Robot();
        java.awt.Rectangle screenRect = new java.awt.Rectangle(CaptureProperty.screenWidth, CaptureProperty.screenHeight);

        // 获取屏幕截图
        java.awt.image.BufferedImage bufferedImage = robot.createScreenCapture(screenRect);

        // 转换为JavaFX的WritableImage
        return SwingFXUtils.toFXImage(bufferedImage, null);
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
            anchorPane.setBackground(new Background(
                    new BackgroundImage(fullScreenShot,
                            BackgroundRepeat.NO_REPEAT,
                            BackgroundRepeat.NO_REPEAT,
                            BackgroundPosition.DEFAULT,
                            BackgroundSize.DEFAULT)));
            // 显示一个全屏遮罩
            maskManager.updateMaskWithHole(0, 0, 0, 0);
            toolbarManager.setFullScreenShot(fullScreenShot);
            captureStage.show();
            // 让蒙层获得焦点，可尽量避免被任务栏遮蔽
            maskManager.getMaskPane().requestFocus();
        });
    }
    
}
