package com.gridrunner;

import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

public class ShieldToken extends Polygon {
    public ShieldToken(double centerX, double centerY, double radius) {
        // Generisanje pravilnog šestougla (6 strana)
        for (int i = 0; i < 6; i++) {
            double angle = 2 * Math.PI * i / 6;
            double x = centerX + radius * Math.cos(angle);
            double y = centerY + radius * Math.sin(angle);
            getPoints().addAll(x, y);
        }
        setFill(Color.DODGERBLUE);
        setStroke(Color.BLUE);
        setStrokeWidth(2);
    }
}