package com.gridrunner;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Transform;
import javafx.scene.transform.Translate;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Level extends Group {

    private List<Rectangle> walls;
    private List<Rectangle> animatedWalls;
    private List<Enemy> enemies;
    private List<Obstacle> obstacles;
    private List<Rectangle> speedUpZones = new ArrayList<>();
    private List<Rectangle> slowDownZones = new ArrayList<>();
    private List<Cannon> cannons = new ArrayList<>();
    private Rectangle goal;
    public double startX, startY;
    private Rectangle start;

    public Level ( String map[], double tileSize, Color wallFillColor, Color wallStrokeColor, Color startColor, Color goalColor ) {
        this.walls = new ArrayList<> ( );
        this.animatedWalls = new ArrayList<> ( );
        this.enemies = new ArrayList<> ();
        this.obstacles = new ArrayList<>();

        Image groundImage = new Image(
                Objects.requireNonNull(getClass().getResource("/ground.jpg")).toExternalForm()
        );

        Rectangle background = new Rectangle(
                map[0].length() * tileSize,
                map.length * tileSize
        );
        background.setFill(new ImagePattern(groundImage));

        super.getChildren().add(background);

        for ( int row = 0; row < map.length; row++ ) {
            for ( int col = 0; col < map[row].length(); col++ ) {

                double positionX = col * tileSize;
                double positionY = row * tileSize;

                switch ( map[row].charAt(col) ) {
                    case '#': {
                        Rectangle wall = new Rectangle ( positionX, positionY, tileSize, tileSize );
                        wall.setFill ( wallFillColor );
                        wall.setStroke ( wallStrokeColor );
                        this.walls.add ( wall );
                        super.getChildren ( ).add ( wall );
                        break;
                    }
                    case 'S': {
                        this.startX = positionX;
                        this.startY = positionY;
                        break;
                    }
                    case 'G': {
                        this.goal = new Rectangle ( positionX, positionY, tileSize, tileSize );
                        this.goal.setFill ( goalColor );
                        super.getChildren ( ).add ( this.goal );
                        break;
                    }
                    case 'O': {
                        Obstacle obstacle = new Obstacle(
                                tileSize,
                                positionX,
                                positionY
                        );
                        obstacles.add(obstacle);
                        getChildren().add(obstacle);
                        break;
                    }
                    case 'U': {
                        Rectangle zone = new Rectangle(positionX, positionY, tileSize, tileSize);
                        zone.setFill(Color.LIGHTGREEN);
                        zone.setOpacity(0.4);
                        speedUpZones.add(zone);
                        getChildren().add(zone);
                        break;
                    }
                    case 'D': {
                        Rectangle zone = new Rectangle(positionX, positionY, tileSize, tileSize);
                        zone.setFill(Color.LIGHTCORAL);
                        zone.setOpacity(0.4);
                        slowDownZones.add(zone);
                        getChildren().add(zone);
                        break;
                    }
                    case 'T': {
                        Rectangle wall = new Rectangle(positionX, positionY, tileSize, tileSize);
                        wall.setFill(wallFillColor);
                        wall.setStroke(wallStrokeColor);
                        walls.add(wall);
                        getChildren().add(wall);

                        Cannon cannon = new Cannon(positionX, positionY, tileSize);
                        cannons.add(cannon);
                        getChildren().add(cannon);
                        break;
                    }
                }
            }
        }
        startAnimatedWalls();
    }

    private void startAnimatedWalls() {
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(2), event -> {
                    for (Rectangle wall : animatedWalls) {
                        wall.setVisible(!wall.isVisible());
                    }
                })
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }


    public List<Rectangle> getAnimatedWalls ( ) { return Collections.unmodifiableList ( this.animatedWalls ); }

    public List<Rectangle> getWalls ( ) { return Collections.unmodifiableList ( this.walls ); }

    public List<Enemy> getEnemies ( ) { return Collections.unmodifiableList ( this.enemies ); }

    public List<Obstacle> getObstacles ( ) { return Collections.unmodifiableList ( this.obstacles ); }

    public List<Rectangle> getSpeedUpZones ( ) { return Collections.unmodifiableList ( this.speedUpZones ); }

    public List<Rectangle> getSlowDownZones ( ) { return Collections.unmodifiableList ( this.slowDownZones ); }

    public List<Cannon> getCannons ( ) { return Collections.unmodifiableList ( this.cannons ); }

    public Rectangle getGoal ( ) { return this.goal; }

    public double getStartX ( ) { return this.startX; }
    public double getStartY ( ) { return this.startY; }
}