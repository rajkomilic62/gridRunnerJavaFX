package com.gridrunner;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import java.util.ArrayList;
import java.util.List;

public class Cannon extends Group {
    private double x, y, tileSize;
    private double shootCooldown = 2.0;
    private double timeSinceLastShot = 0;
    private List<Circle> projectiles = new ArrayList<>();

    public Cannon(double x, double y, double tileSize) {
        this.x = x;
        this.y = y;
        this.tileSize = tileSize;


        Circle barrel = new Circle(x + tileSize / 2, y + tileSize / 2, tileSize * 0.25);
        barrel.setFill(Color.BLACK);
        getChildren().add(barrel);
    }

    public void update(double dt, Group root) {
        timeSinceLastShot += dt;
        if (timeSinceLastShot >= shootCooldown) {
            timeSinceLastShot = 0;

            Circle projectile = new Circle(x + tileSize / 2, y + tileSize / 2, 6);
            projectile.setFill(Color.ORANGERED);
            projectiles.add(projectile);
            root.getChildren().add(projectile);
        }


        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Circle p = projectiles.get(i);
            p.setCenterX(p.getCenterX() + 180 * dt);


            if (p.getCenterX() > Constants.WINDOW_WIDTH) {
                root.getChildren().remove(p);
                projectiles.remove(i);
            }
        }
    }

    public List<Circle> getProjectiles() {
        return projectiles;
    }
}