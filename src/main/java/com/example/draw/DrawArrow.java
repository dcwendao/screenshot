package com.example.draw;

import com.example.DrawShape;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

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
    public void updateShape(double startPointX, double startPointY, double x, double y) {
        setStartX(startPointX);
        setStartY(startPointY);
        setEndX(x);
        setEndY(y);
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
