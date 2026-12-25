package com.gridrunner;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Coin extends Circle {

    public Coin(double radius, double centerX, double centerY) {

        super(radius);
        setCenterX(centerX);
        setCenterY(centerY);


        setFill(Color.GOLD);
        setStroke(Color.DARKGOLDENROD);
        setStrokeWidth(2);
    }
}