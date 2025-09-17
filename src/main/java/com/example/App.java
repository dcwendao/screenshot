package com.example;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.awt.AWTException;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.Toolkit;
import java.awt.TrayIcon;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

/**
 * 项目编码问题会导致graalvm打包失败，
 * graalvm默认是GBK编码，
 * 将除了自写代码的编码可以为UTF-8，其它文件编码改为GBK，即项目编码应为GBK
 */
public class App extends Application implements ScreenShotEventManager.ScreenShotListener {

    private CutAction cutAction;
    /**
     * 截图活动状态
     */
    public static volatile boolean isCaptureActive = false;
    
    /**
     * 启动
     * @param primaryStage 程序主窗口
     * @throws Exception
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setIconified(false);
        this.cutAction = new CutAction(primaryStage);
        
        // 关闭窗口时不结束运行
        Platform.setImplicitExit(false);
        // 任务栏图标
//        primaryStage.getIcons().add(new javafx.scene.image.Image("image/icon.png"));
        trayManagement();
        // 监听全局键盘快捷键
        listenGlobalKeyEvent();

        // 注册截图事件监听器
        ScreenShotEventManager.getInstance().addListener(this);
//        Text label = new Text("Hello World!");
//        label.setFont(new Font( "Arial",20));
//        GridPane stack = new GridPane();
//        stack.add(label, 0, 0);
//
//        Scene scene = new Scene(stack, 400, 300);
//
//        primaryStage.setTitle("Screen Shot App");
//        primaryStage.setScene(scene);
//        primaryStage.show();
    }

    /**
     * 托盘管理
     */
    public void trayManagement() {
        if (SystemTray.isSupported()) {
            SystemTray tray = SystemTray.getSystemTray();
            // 用相对于项目根目录的绝路名称路径（带"/"）来找图片
            Image image = Toolkit.getDefaultToolkit().getImage(App.class.getResource("/image/icon.png"));

            TrayIcon trayIcon = new TrayIcon(image, "Screen Shot App");
            trayIcon.setImageAutoSize(true);

            MenuItem cutItem = new MenuItem("截图");
            MenuItem exitItem = new MenuItem("退出");
            // ActionListener中的代码运行于子线程，
            // 和系统解界面交互时需使用Platform.runLater确保操作代码运行于JavaFX Application Thread
            cutItem.addActionListener(cutAction);
            exitItem.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    Platform.exit();
                    System.exit(0);
                }
            });

            PopupMenu popup = new PopupMenu();
            popup.add(cutItem);
            popup.add(exitItem);

            trayIcon.setPopupMenu(popup);

            try {
                tray.add(trayIcon);
            } catch (AWTException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 全局事件监听要运行于JavaFX Application Thread才能在javafx程序运行时监听到事件
     */
    private void listenGlobalKeyEvent() {
        // 监听键盘
        try {
            GlobalScreen.registerNativeHook();
        }
        catch (NativeHookException ex) {
            System.err.println("There was a problem registering the native hook.");
            System.err.println(ex.getMessage());

            System.exit(1);
        }
        GlobalScreen.addNativeKeyListener(new GlobalKeyListener());
        
    }

    public static void main(String[] args) {
        System.out.println("Hello World!");
        launch(args);
        
    }

    @Override
    public void onScreenShotRequested() {
        if (isCaptureActive) {
            System.out.println("截图已在进行中，忽略请求");
            return;
        }
        isCaptureActive = true;
        System.out.println("开始处理截图请求");
        // 在JavaFX线程中执行截图操作
        Platform.runLater(() -> {
            // 创建ActionEvent模拟托盘菜单点击
            ActionEvent event = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "SCREENSHOT");
            cutAction.actionPerformed(event);
        });
    }

    @Override
    public void closeScreenShot() {
        if (isCaptureActive) {
            Platform.runLater(() -> {
                cutAction.getToolbarManager().closeCurrentWindow();
            });
        }
    }

    // 提供方法让截图功能在完成后调用
    public static void onCaptureFinished() {
        isCaptureActive = false;
        System.out.println("截图完成，状态已重置");
    }
    
}
