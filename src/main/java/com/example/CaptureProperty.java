package com.example;

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;

/**
 * <p>存储截图要用的一些相关属性</p>
 *
 * @author dc
 * @date 2025-09-16
 **/
public class CaptureProperty {
    /**
     * 屏幕宽度
     */
    public static int screenWidth;
    /**
     * 屏幕高度
     */
    public static int screenHeight;
    /**
     * 屏幕X轴缩放比例
     */
    public static double scaleX;
    /**
     * 屏幕Y轴缩放比例
     */
    public static double scaleY;

    /**
     * 截图活动状态
     */
    public static volatile boolean isCaptureActive = false;

    /**
     * 是否处于滚动截图
     */
    public static volatile boolean isScrollingActive = false;

    static {
        Screen screen = Screen.getPrimary();
        System.out.println(screen.getDpi());
        scaleX = screen.getOutputScaleX();
        scaleY = screen.getOutputScaleY();

        System.out.println("scaleX:" + scaleX + " scaleY:" + scaleY);
        // 获取主屏幕尺寸
        Rectangle2D screenBounds = screen.getBounds();
        screenWidth = (int) screenBounds.getWidth();
        screenHeight = (int) screenBounds.getHeight();
        System.out.println("screenWidth:" + screenWidth + " screenHeight:" + screenHeight);
    }
    
}
