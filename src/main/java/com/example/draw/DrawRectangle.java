package com.example.draw;

import com.example.DrawShape;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * <p>用于绘画长方形</p>
 *
 * @author dc
 * @date 2025-09-29
 **/
public class DrawRectangle extends Rectangle implements DrawShape,Cloneable {
    public DrawRectangle() {
        super();
        setFill(Color.TRANSPARENT);
        setStroke(Color.SKYBLUE);
        setStrokeWidth(2);
        setMouseTransparent(true);
    }
    public DrawRectangle(Color color, double thickness) {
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
    public void updateShape(double startPointX, double startPointY, double x, double y) {
        System.out.println("updateShape:" + startPointX + ":" + startPointY + ":" + x + ":" + y);
        // 计算基点坐标，开始点和当前点哪个的x选哪个，哪个的y小选那个
        double baseX = Math.min(startPointX, x);
        double baseY = Math.min(startPointY, y);
        double width = Math.abs(startPointX - x);
        double height = Math.abs(startPointY - y);
        setX(baseX);
        setY(baseY);
        setWidth(width);
        setHeight(height);
    }
    
    @Override
    public DrawShape clone() {
        return new DrawRectangle();
    }
}
