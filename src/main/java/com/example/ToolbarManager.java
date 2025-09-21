package com.example;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableBooleanValue;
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
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.robot.Robot;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
    private ScheduledFuture<?> countdownFuture;
    private ScheduledFuture<?> saveTaskFuture;

    /**
     * 锁，避免并发点击
     */
    private final Object lock = new Object();
    /**
     * 是否点击选中区域
     */
    private boolean isClickSelectionRect = false;
    /**
     * 是否正在滚动选中区域
     */
    private final SimpleBooleanProperty isScrolling = new SimpleBooleanProperty(false);

    /**
     * 滚动时保存的截图列表
     */
    private final List<WritableImage> frameList = new ArrayList<>(200);


    // 工具栏字段

    private final HBox toolbar;
    private Button confirmButton;
    private Button cancelButton;
    private Button saveButton;
    private Button moreButton;

    public ToolbarManager(PaneManager paneManager) {
        this.paneManager = paneManager;
        executorService = new ScheduledThreadPoolExecutor(6);
        toolbar = createToolbar();
        for (int i = 0; i < 200; i++) {
            frameList.add(null);
        }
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
     *
     * @param x      选择区域左下角坐标的x坐标
     * @param y      选择区域左下角坐标的y坐标
     * @param width  选择区域的宽度
     * @param height 选择区域高度
     */
    private WritableImage getSelectedArea(double x, double y, double width, double height) {
        WritableImage selectedArea = new WritableImage((int) width, (int) height);
        PixelReader reader = fullScreenShot.getPixelReader();
        PixelWriter writer = selectedArea.getPixelWriter();

        for (int i = 0; i < (int) width; i++) {
            for (int j = 0; j < (int) height; j++) {
                Color color = reader.getColor((int) x + i, (int) y + j);
                writer.setColor(i, j, color);
            }
        }
        return selectedArea;
    }

    /**
     * 复制选择区域
     *
     * @param x      选择区域左下角坐标的x坐标
     * @param y      选择区域左下角坐标的y坐标
     * @param width  选择区域的宽度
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
     *
     * @param x      选择区域左下角坐标的x坐标
     * @param y      选择区域左下角坐标的y坐标
     * @param width  选择区域的宽度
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
    private int num = 0;
    /**
     * <p>滚动选择区域。</p>
     * <p>不同程序间的窗口无法传递滚动事件，
     * 被选择区域如果设置 <code>Color.TRANSPARENT</code> ，就无法再捕获事件，选择区域会成为真正的空洞，点击和滚动均会使得焦点转移到空洞后的其它程序窗口，
     * 此时鼠标可对其它程序的窗口进行各种操作，这不是一个好的现象，只能滚动才是我们想要的；<br>
     * 被选择区域如果设置 <code>Color.rgb(255, 255, 255, 0.01)</code> 浅色蒙层，就可以捕获事件，但是事件无法传递到其它程序的窗口，用 {@code Robot} 也不行，这也许涉及到进程安全问题，
     * 需要用更底层的API实现，这会很复杂。</p>
     * <p>所以这里用了一个简易的替代方案，用一个透明的白色蒙层来捕获滚动事件，一旦发生滚动就去除蒙层，这样滚动事件就直接作用于其它程序窗口了，但又用一个定时添加蒙层的方式来不让用户可对被选择区域进行除滚动外的其它操作。</p>
     *
     * @param x      选择区域左下角坐标的x坐标
     * @param y      选择区域左下角坐标的y坐标
     * @param width  选择区域的宽度
     * @param height 选择区域的高度
     */
    private void scrollingSelectedArea(double x, double y, double width, double height) {
        // 取消背景阻挡，让选定区域可滚动
        paneManager.getRootPane().setBackground(Background.EMPTY);

        Rectangle selectionRect = paneManager.getSelectionRect();
        Robot robot = new Robot();
        // 定时给选定区域添加蒙层，时间调小可尽量让用户能成功点击到蒙层
//        rectMaskTaskFuture = executorService.scheduleAtFixedRate(() -> {
//            selectionRect.setFill(Color.rgb(255, 255, 255, 0.01));
//        }, 0, 5, TimeUnit.MILLISECONDS);
        selectionRect.setFill(Color.rgb(255, 255, 255, 0.01));
        // 蒙层检测到滚动则取消蒙层进行滚动
        scrollHandler = event -> {
            // robot操作必须放在javafx线程中执行才能生效
            Platform.runLater(() -> {
                isScrolling.set(true);
                // 倒计时开始
                restartCountdown();
                
                selectionRect.setFill(Color.TRANSPARENT);
                // 有些滚动事件作用于蒙层，有些滚动事件作用于其它程序窗口，这里将被拦截在蒙层的滚动事件转接到其它程序窗口
                System.out.println("滚动事件");
                System.out.println(event.getDeltaY());
                System.out.println(num++);
                int step = event.getDeltaY() > 0 ? -1 : 1;
//                saveFrame(frameList, x, y, width, height, step);
                // event.getDeltaY() 是滚轮滚动一格像素值，且符号与屏幕坐标系相反，即负数为向下滚动，正数为向上滚动
                // mouseWheel接收的参数为滚轮滚动格数，且符号与屏幕坐标系相同，即负数为向上滚动，正数为向下滚动
                // mouseWheel的模拟滚动又会触发透明蒙层的滚动监听，但似乎不会重复滚动，系统将短时间的滚动事件合并为了一次
//                Platform.requestNextPulse();
            });
        };
        selectionRect.setOnScroll(scrollHandler);
        
        
        // 点击选定区域蒙层则取消蒙层然后自动滑动
        clickHandler = event -> {
            // 加锁防止快速点击导致多次提交定时任务
            synchronized (lock) {
                // 如果已经点击了选定区域，再次点击则取消自动滑动
                if (isClickSelectionRect) {
                    scrollTaskFuture.cancel(true);
                    // 重置点击状态
                    isClickSelectionRect = false;
                    // 直接返回避免继续提交滑动任务
                    return;
                }
                isClickSelectionRect = true;

                // 添加定时任务，每隔一段时间滚动一次，定时滚动会触发setOnScroll滚动监听
                // 时间间隔越大，用户点击到蒙层的概率越大，如果用户没成功点击到蒙层，则会停止滚动失败
                scrollTaskFuture = executorService.scheduleAtFixedRate(() -> {
                    // 让robot操作运行于JavaFX UI线程，Platform.runLater需处于任务内部，如果在任务外面则robot操作依然在其它线程中，会导致robot操作失败
                    Platform.runLater(() -> {
                        robot.mouseMove(robot.getMouseX(), robot.getMouseY());
                        // 这里的滚动格数影响实际滚动距离的可能较小，因为大概率会触发滚动监听
                        // 而上面的setOnScroll滚动监听控制的滚动距离一次为1格
                        robot.mouseWheel(1);
                    });
                }, 0, 400, TimeUnit.MILLISECONDS);
            }
        };
        selectionRect.setOnMouseClicked(clickHandler);
        
        // 固定时间间隔对选中区域截图
//        saveFrame(frameList, x, y, width, height);
//        isScrolling.addListener((observable, oldValue, newValue) -> { 
//            // 处于滚动状态则截图，否则停止截图节约资源
//            if (newValue) {
//                saveTaskFuture = executorService.scheduleAtFixedRate(() -> {
//                    saveFrame(frameList, x, y, width, height);
//                }, 0, 30, TimeUnit.MILLISECONDS);
//            } else {
//                saveTaskFuture.cancel(false);
//            }
//        });
    }

    private int scrollIndex = 100;
    /**
     * 保存截屏到列表中
     */
    // todo 需要判断上下滚动，编排截图在列表中的位置
    private void saveFrame(List<WritableImage> frameList, double x, double y, double width, double height, int step) {
        Robot robot = new Robot();
        WritableImage frame = robot.getScreenCapture(null, x, y, width, height);
        while (frameList.get(scrollIndex + step) != null) {
            scrollIndex = scrollIndex + step;
        }
        frameList.set(scrollIndex + step, frame);
    }

    /**
     * 倒计时，如果50ms内没有没执行，则认为鼠标滚轮处于静止状态
     */
    private void restartCountdown() {
        // 取消之前的倒计时 
        if (countdownFuture != null && !countdownFuture.isDone())  {
            countdownFuture.cancel(false);
        }
        // 开始新的倒计时 
        countdownFuture = executorService.schedule(()  -> {
            // 使用javafx 线程更新值，这样isScrolling的值对于javafx线程就始终是可见的
            Platform.runLater(() -> {
                // 倒计时结束，滚动状态为否
                isScrolling.set(false);
            });
        }, 50, TimeUnit.MILLISECONDS);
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

        Stage captureStage = paneManager.getCaptureStage();
        if (captureStage != null) {
            captureStage.close();
        }
        isCaptureActive = false;
        isScrollingActive = false;
        System.out.println("截图完成，状态已重置");
    }

    public void closeThreadPool() {
        executorService.shutdownNow();
    }

}
