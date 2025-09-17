package com.example;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>按键事件管理器</p>
 *
 * @author dc
 * @date 2025-09-16
 **/
public class ScreenShotEventManager {
    private static ScreenShotEventManager instance;
    private List<ScreenShotListener> listeners = new ArrayList<>();

    public static ScreenShotEventManager getInstance() {
        if (instance == null) {
            instance = new ScreenShotEventManager();
        }
        return instance;
    }

    public void addListener(ScreenShotListener listener) {
        listeners.add(listener);
    }

    public void removeListener(ScreenShotListener listener) {
        listeners.remove(listener);
    }

    public void triggerScreenShot() {
        for (ScreenShotListener listener : listeners) {
            listener.onScreenShotRequested();
        }
    }
    public void closeScreenShot() {
        for (ScreenShotListener listener : listeners) {
            listener.closeScreenShot();
        }
    }

    public interface ScreenShotListener {
        /**
         * 截屏请求
         */
        default void onScreenShotRequested(){}

        /**
         * 关闭当前窗口
         */
        default void closeScreenShot(){}
    }
}
