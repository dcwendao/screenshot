package com.example;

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
public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // 关闭窗口时不结束运行
        Platform.setImplicitExit(false);
        // 任务栏图标
        primaryStage.getIcons().add(new javafx.scene.image.Image("image/icon.png"));      
        trayManagement(primaryStage);
        Text label = new Text("Hello World!");
        label.setFont(new Font( "Arial",20));
        GridPane stack = new GridPane();
        stack.add(label, 0, 0);

        Scene scene = new Scene(stack, 400, 300);

        primaryStage.setTitle("Screen Shot App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * 托盘管理
     */
    public void trayManagement(Stage primaryStage) {
        if (SystemTray.isSupported()) {
            SystemTray tray = SystemTray.getSystemTray();
            // 用相对于项目根目录的绝路名称路径（带"/"）来找图片
            Image image = Toolkit.getDefaultToolkit().getImage(App.class.getResource("/image/icon.png"));

            TrayIcon trayIcon = new TrayIcon(image, "Screen Shot App");
            trayIcon.setImageAutoSize(true);
            trayIcon.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    // 点击了鼠标左键
                    if (e.getButton() == MouseEvent.BUTTON1) {
                        Platform.runLater(() -> {
                            primaryStage.toFront();
                            primaryStage.setIconified(false);
                            primaryStage.show();
                        });
                    }
                }
            });

            MenuItem cutItem = new MenuItem("截图");
            MenuItem exitItem = new MenuItem("退出");
            cutItem.addActionListener(new CutAction(primaryStage));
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

            primaryStage.setOnCloseRequest(event -> {
                showNotification(trayIcon, "Application minimized to tray.");
            });
        }
    }
    private void showNotification(TrayIcon trayIcon, String message) {
        trayIcon.displayMessage("Notification", message, TrayIcon.MessageType.INFO);
    }

    public static void main(String[] args) {
        System.out.println("Hello World!");
        launch(args);
    }
}
