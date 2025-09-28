package com.example;

import javafx.scene.Group;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * <p>遮罩管理</p>
 *
 * @author dc
 * @date 2025-09-16
 **/
public class MaskManager {
    private Rectangle selectionRect;
    private Rectangle topMask, bottomMask, leftMask, rightMask;
    private AnchorPane maskPane;
    private static final Color MASK_COLOR = Color.color(0, 0, 0, 0.5);


    public MaskManager() {
        initializeMasks();
    }

    /**
     * 初始化遮罩组件
     */
    private void initializeMasks() {
        // 创建一个父布局
        this.maskPane = new AnchorPane();
        // 设置遮罩大小为全屏，即锚点距离四边为0
        AnchorPane.setTopAnchor(maskPane, 0.0);
        AnchorPane.setBottomAnchor(maskPane, 0.0);
        AnchorPane.setLeftAnchor(maskPane, 0.0);
        AnchorPane.setRightAnchor(maskPane, 0.0);

        selectionRect = new Rectangle();
        // 设置选择区域矩形（默认不可见）
        selectionRect.setStroke(Color.SKYBLUE); // 设置边框颜色
        selectionRect.setStrokeWidth(2); // 设置边框宽度
        selectionRect.setFill(Color.TRANSPARENT); // 设置填充颜色


        topMask = new Rectangle();
        bottomMask = new Rectangle();
        leftMask = new Rectangle();
        rightMask = new Rectangle();

        topMask.setFill(MASK_COLOR);
        bottomMask.setFill(MASK_COLOR);
        leftMask.setFill(MASK_COLOR);
        rightMask.setFill(MASK_COLOR);
        
        maskPane.getChildren().addAll(topMask, bottomMask, leftMask, rightMask);
    }

    /**
     * 更新遮罩层，复用已有元素提高性能<br>
     * 矩形遮罩的坐标和宽高都是相对于屏幕左上角
     * @param x 矩形左上点的x坐标
     * @param y 矩形左上点的y坐标
     * @param width 矩形的宽度
     * @param height 矩形的高度
     */
    public void updateMaskWithHole(double x, double y, double width, double height) {
        // 设置选择矩形的起始位置和大小
        selectionRect.setX(x);
        selectionRect.setY(y);
        selectionRect.setWidth(width);
        selectionRect.setHeight(height);
        selectionRect.setVisible(true);
        
        // 更新四个遮罩矩形的位置和大小，大小于判断是处理边框在屏幕边界上的情况，边框处于屏幕边界时只需要更少的遮罩

        // 下方遮罩，未框选时会占满屏幕
        // 将下方遮罩的更新放在最前面并去掉遮罩的隐藏是为了当鼠标按下时避免空洞闪烁的情况，
        // 空洞闪烁的原因是鼠标按下时，其它遮罩元素会先隐藏，导致大面积空洞，然后再被下方遮罩覆盖全屏，这样会产生闪烁
        bottomMask.setX(0);
        bottomMask.setY(y + height);
        bottomMask.setWidth(CaptureProperty.screenWidth);
        bottomMask.setHeight(CaptureProperty.screenHeight - (y + height));
        bottomMask.setVisible(true);

        // 上方遮罩
        topMask.setX(0);
        topMask.setY(0);
        topMask.setWidth(CaptureProperty.screenWidth);
        topMask.setHeight(y);
        topMask.setVisible(true);

        // 左方遮罩
        leftMask.setX(0);
        leftMask.setY(y);
        leftMask.setWidth(x);
        leftMask.setHeight(height);
        leftMask.setVisible(true);

        // 右方遮罩
        rightMask.setX(x + width);
        rightMask.setY(y);
        rightMask.setWidth(CaptureProperty.screenWidth - (x + width));
        rightMask.setHeight(height);
        rightMask.setVisible(true);

    }

    public AnchorPane getMaskPane() {
        return maskPane;
    }
    public Rectangle getSelectionRect() {
        return selectionRect;
    }
}
