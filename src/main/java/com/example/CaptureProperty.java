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
     * 截图活动状态
     */
    public static volatile boolean isCaptureActive = false;

    /**
     * 是否处于滚动截图
     */
    public static volatile boolean isScrollingActive = false;

    static {
        // 获取主屏幕尺寸
        Rectangle2D screenBounds = Screen.getPrimary().getBounds();
        screenWidth = (int) screenBounds.getWidth();
        screenHeight = (int) screenBounds.getHeight();
    }
    
}
