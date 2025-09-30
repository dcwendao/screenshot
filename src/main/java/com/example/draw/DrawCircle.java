package com.example.draw;

import com.example.DrawShape;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * <p>画圆形</p>
 *
 * @author dc
 * @date 2025-09-29
 **/
public class DrawCircle extends Circle implements DrawShape {
    private static DrawShape drawShape;
    
    public DrawCircle() {
        super();
        setFill(Color.TRANSPARENT);
        setStroke(Color.RED);
        setStrokeWidth(2);
        setMouseTransparent(true);
    }
    public DrawCircle(Color color, double thickness) {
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
        // 计算基点坐标，开始点和当前点哪个的x选哪个，哪个的y小选那个
        double baseX = Math.min(startPointX, x);
        double baseY = Math.min(startPointY, y);
        double width = Math.abs(startPointX - x);
        double height = Math.abs(startPointY - y);
        setCenterX(baseX + width / 2);
        setCenterY(baseY + height / 2);
        setRadius(Math.sqrt(Math.pow(width, 2) + Math.pow(height, 2)) / 2);
    }
    
    public static DrawShape getSingleInstance() {
        if (drawShape == null) {
            drawShape = new DrawCircle();
        }
        return drawShape;
    }
    public static void clearSingleInstance() {
        drawShape = null;
    }

}
