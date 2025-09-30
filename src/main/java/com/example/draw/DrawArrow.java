package com.example.draw;

import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

/**
 * <p>画箭头</p>
 *
 * @author dc
 * @date 2025-09-29
 **/
public class DrawArrow extends Line implements DrawShape {
    private static DrawShape drawShape;
    
    public DrawArrow() {
        super();
        setFill(Color.TRANSPARENT);
        setStroke(Color.RED);
        setStrokeWidth(1);
        setMouseTransparent(true);
    }
    public DrawArrow(Color color, double thickness) {
        super();
        setFill(Color.TRANSPARENT);
        setStroke(color);
        setStrokeWidth(thickness);
        setMouseTransparent(true);
    }

    @Override
    public double getDrawThickness() {
        return getStrokeWidth();
    }

    @Override
    public Color getDrawColor() {
        return (Color) getStroke();
    }

    @Override
    public void updateShape(Rectangle selectionArea, double startPointX, double startPointY, double x, double y) {
        // 计算绘图图形对于选中区域左上点的相对坐标
        double relativeStartX = startPointX - selectionArea.getX();
        double relativeStartY = startPointY - selectionArea.getY();
        double relativeX = x - selectionArea.getX();
        double relativeY = y - selectionArea.getY();

        if (relativeX > selectionArea.getWidth()) {
            relativeX = selectionArea.getWidth();
        }
        if (relativeY > selectionArea.getHeight()) {
            relativeY = selectionArea.getHeight();
        }
        if (relativeX < 0) {
            relativeX = 0;
        }
        if (relativeY < 0) {
            relativeY = 0;
        }
        
        setStartX(relativeStartX);
        setStartY(relativeStartY);
        setEndX(relativeX);
        setEndY(relativeY);
    }
    
    public static DrawShape getSingleInstance() {
        if (drawShape == null) {
            drawShape = new DrawArrow();
        }
        return drawShape;
    }
    public static void clearSingleInstance() {
        drawShape = null;
    }
    
}
