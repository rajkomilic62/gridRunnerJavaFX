package com.gridrunner;

import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class Obstacle extends Group {

    private final Rectangle upperBar;
    private final Rectangle lowerBar;
    private final Rectangle diamond;

    public Obstacle(double tileSize, double x, double y) {
        // Širina krka
        double barWidth = tileSize * 0.12;
        // ZAHTEV: Produžena elisa za 0.5 dužine (sa tileSize na tileSize * 1.5)
        double barLength = tileSize * 1.5;

        // Gornji krak elise
        upperBar = new Rectangle(barWidth, barLength);
        upperBar.setFill(Color.DARKVIOLET);
        upperBar.setX(x + tileSize / 2 - barWidth / 2);
        upperBar.setY(y + tileSize / 2 - barLength);

        // Donji krak elise
        lowerBar = new Rectangle(barWidth, barLength);
        lowerBar.setFill(Color.DARKVIOLET);
        lowerBar.setX(x + tileSize / 2 - barWidth / 2);
        lowerBar.setY(y + tileSize / 2);

        // Centralni dijamant
        diamond = new Rectangle(tileSize * 0.4, tileSize * 0.4);
        diamond.setFill(Color.DARKVIOLET);
        diamond.setX(x + tileSize / 2 - diamond.getWidth() / 2);
        diamond.setY(y + tileSize / 2 - diamond.getHeight() / 2);
        diamond.setRotate(45);

        // Dodajemo sve direktno u grupu na nivou ekrana
        getChildren().addAll(upperBar, lowerBar, diamond);

        // Kreiranje rotacije koja vrti i gornji i donji krak istovremeno oko centra elise
        // Centar rotacije postavljamo tačno u sredinu pločice
        double pivotX = x + tileSize / 2;
        double pivotY = y + tileSize / 2;

        RotateTransition rtUpper = new RotateTransition(Duration.seconds(3), upperBar);
        rtUpper.setByAngle(360);
        rtUpper.setInterpolator(Interpolator.LINEAR);
        rtUpper.setCycleCount(Timeline.INDEFINITE);
        upperBar.setTranslateX(0); // Reset transformacija da ne kvare pivot

        // Postavljanje tačke oko koje se krakovi vrte
        javafx.scene.transform.Rotate rotateUpper = new javafx.scene.transform.Rotate(0, pivotX, pivotY);
        upperBar.getTransforms().add(rotateUpper);

        javafx.scene.transform.Rotate rotateLower = new javafx.scene.transform.Rotate(0, pivotX, pivotY);
        lowerBar.getTransforms().add(rotateLower);

        // Pokretanje animacije menjanjem ugla na transformacijama
        Timeline timeline = new Timeline(
                new javafx.animation.KeyFrame(Duration.millis(16), event -> {
                    double trenutniUgao = (System.currentTimeMillis() / 10.0) % 360;
                    rotateUpper.setAngle(trenutniUgao);
                    rotateLower.setAngle(trenutniUgao);
                })
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    public Rectangle getUpperBar() { return upperBar; }
    public Rectangle getLowerBar() { return lowerBar; }
    public Rectangle getDiamond() { return diamond; }
}