package com.example;

import javafx.embed.swing.SwingFXUtils;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.robot.Robot;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static com.example.CaptureProperty.isCaptureActive;
import static com.example.CaptureProperty.isScrollingActive;

/**
 * <p>提示工具</p>
 *
 * @author dc
 * @date 2025-09-16
 **/
public class ToolbarManager {
    private final PaneManager paneManager;
    private WritableImage fullScreenShot;
    
    private final ScheduledExecutorService executorService;

    // 事件处理器
    
    private EventHandler<ScrollEvent> scrollHandler;
    private EventHandler<MouseEvent> clickHandler;
    
    // 定时任务
    
    private ScheduledFuture<?> scrollTaskFuture;
    private ScheduledFuture<?> rectMaskTaskFuture;

    // 工具栏字段
    
    private final HBox toolbar;
    private Button confirmButton;
    private Button cancelButton;
    private Button saveButton;
    private Button moreButton;

    public ToolbarManager(PaneManager paneManager) {
        this.paneManager = paneManager;
        executorService = new ScheduledThreadPoolExecutor(2);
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
        bindToolbarEvents(x, y, width, height);
    }

    private void bindToolbarEvents(double x, double y, double width, double height) {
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
            isScrollingActive = true;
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

            File file = fileChooser.showSaveDialog(paneManager.getCaptureStage());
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
     * <p>滚动选择区域。</p>
     * <p>不同程序间的窗口无法传递滚动事件，
     * 被选择区域如果设置 <code>Color.TRANSPARENT</code> ，就无法再捕获事件，选择区域会成为真正的空洞，点击和滚动均会使得焦点转移到空洞后的其它程序窗口，
     * 此时鼠标可对其它程序的窗口进行各种操作，这不是一个好的现象，只能滚动才是我们想要的；<br>
     * 被选择区域如果设置 <code>Color.rgb(255, 255, 255, 0.01)</code> 浅色蒙层，就可以捕获事件，但是事件无法传递到其它程序的窗口，用 {@code Robot} 也不行，这也许涉及到进程安全问题，
     * 需要用更底层的API实现，这会很复杂。</p>
     * <p>所以这里用了一个简易的替代方案，用一个透明的白色蒙层来捕获滚动事件，一旦发生滚动就去除蒙层，这样滚动事件就直接作用于其它程序窗口了，但又用一个定时添加蒙层的方式来不让用户可对被选择区域进行除滚动外的其它操作。</p>
     * @param x 选择区域左下角坐标的x坐标
     * @param y 选择区域左下角坐标的y坐标
     * @param width 选择区域的宽度
     * @param height 选择区域的高度
     */
    private void scrollingSelectedArea (double x, double y, double width, double height) {
        // 取消背景阻挡，让选定区域可滚动
        paneManager.getRootPane().setBackground(null);
        
        Rectangle selectionRect = paneManager.getSelectionRect();
        Robot robot = new Robot();
        // 定时给选定区域添加蒙层
        rectMaskTaskFuture =  executorService.scheduleAtFixedRate(() -> {
            selectionRect.setFill(Color.rgb(255, 255, 255, 0.01));
        }, 0, 500, TimeUnit.MILLISECONDS);
        
        // 检测到滚动则取消蒙层进行滚动
        scrollHandler = event -> {
            selectionRect.setFill(Color.TRANSPARENT);
            robot.mouseWheel((int) event.getDeltaY());
        };
        selectionRect.setOnScroll(scrollHandler);
        
        // 点击选定区域蒙层则取消蒙层然后自动滑动
        clickHandler = event -> {
            selectionRect.setFill(Color.TRANSPARENT);
            scrollTaskFuture = executorService.schedule(() -> {
                robot.mouseClick(MouseButton.PRIMARY);
                robot.mouseWheel(100);
            }, 500, TimeUnit.MILLISECONDS);
        };
        selectionRect.setOnMouseClicked(clickHandler);
    }


    /**
     * 清除选择区域和工具栏
     */
    public void clearArea() {
        Rectangle selectionRect = paneManager.getSelectionRect();
        selectionRect.setVisible(false);
        selectionRect.setWidth(0);
        selectionRect.setHeight(0);
        // 移除滚动截图添加的事件处理器
        if (scrollHandler != null) {
            selectionRect.removeEventHandler(ScrollEvent.SCROLL, scrollHandler);
        }
        if (clickHandler != null) {
            selectionRect.removeEventHandler(MouseEvent.MOUSE_CLICKED, clickHandler);
        }
        if (rectMaskTaskFuture != null) {
            rectMaskTaskFuture.cancel(true);
        }
        if (scrollTaskFuture != null) {
            scrollTaskFuture.cancel(true);
        }
        
        toolbar.setVisible(false);
    }
    
    /**
     * 通用的关闭当前窗口方法
     */
    public void closeCurrentWindow() {
        clearArea();
        
        Stage captureStage =  paneManager.getCaptureStage();
        if (captureStage != null) {
            captureStage.close();
        }
        isCaptureActive = false;
        isScrollingActive = false;
        System.out.println("截图完成，状态已重置");
    }

}
