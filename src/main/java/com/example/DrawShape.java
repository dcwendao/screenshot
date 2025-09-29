package com.example;

import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

/**
 * <p>绘画图形接口</p>
 *
 * @author dc
 * @date 2025-09-29
 **/
public interface DrawShape {
    /**
     * 获取粗细
     * @return thickness 轮廓粗细 单位px
     */
    double getDrawThickness();
    /**
     * 获取颜色
     * @return 颜色
     */
    Color getDrawColor();
    /**
     * 更新图形
     * @param startPointX 起点相对于选中区域左上点的X
     * @param startPointY 起点相对于选中区域左上点的Y
     * @param x 当前点相对于选中区域左上点的X
     * @param y 当前点相对于选中区域左上点的Y
     */
    void updateShape(double startPointX, double startPointY, double x, double y);

    /**
     * 获取图形类型
     * @return 图形类型
     */
    default Shape getShape() {
        if (this instanceof Shape) {
            return (Shape) this;
        } else {
            throw new UnsupportedOperationException("Cannot cast to Shape");
        }
    }
}
