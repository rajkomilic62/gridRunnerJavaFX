package com.gridrunner;

import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Translate;

import java.util.ArrayList;
import java.util.List;

public class Enemy extends Rectangle {
    private final Translate position;

    private double centerX;
    private double centerY;

    private double speed;
    private int direction = 1;

    private final List<Rectangle> walls;

    public Enemy(
            double size,
            double x,
            double y,
            double speed,
            List<Rectangle> walls
    ) {

        super(size, size);

        setFill(Color.DARKRED);
        setStroke(Color.BLACK);

        this.centerX = x;
        this.centerY = y;

        this.speed = speed;

        this.walls = walls;

        this.position = new Translate(centerX, centerY);
        getTransforms().add(position);
    }

    private boolean hitsWall() {

        for (Rectangle wall : walls) {

            if (this.getBoundsInParent().intersects(wall.getBoundsInParent())) {
                return true;
            }

        }

        return false;
    }

    public void update(double dt) {

        double newY = centerY + direction * speed * dt;

        position.setY(newY);

        if (hitsWall()) {

            double oldY = centerY;

            newY = centerY + direction * speed * dt;

            position.setY(newY);

            if (hitsWall()) {

                position.setY(oldY);
                direction *= -1;

            }
            else {

                centerY = newY;

            }

        } else {

            centerY = newY;

        }
    }
}
