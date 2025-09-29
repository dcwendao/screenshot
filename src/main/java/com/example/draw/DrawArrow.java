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
    public DrawArrow() {
        super();
        setStrokeWidth(1);
    }
    public DrawArrow(Color color) {
        super();
        setFill(Color.TRANSPARENT);
        setStroke(color);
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
    
}
