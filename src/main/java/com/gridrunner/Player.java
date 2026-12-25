package com.gridrunner;

import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.transform.Translate;

import java.util.List;

public class Player extends Polygon {

    private Translate position;
    private double centerX, centerY, radius;
    private Shape visualShape;

    public Player ( double radius, double positionX, double positionY, String type ) {
        super();
        this.radius = radius;
        this.centerX = positionX + radius;
        this.centerY = positionY + radius;

        if ( type.equals ( "Medium" ) ) {

            int sides = 8;
            for ( int i = 0; i < sides; i++ ) {
                double angle = ( 2 * Math.PI * i / sides );
                double x = radius * Math.cos ( angle );
                double y = radius * Math.sin ( angle );
                this.getPoints ( ).addAll ( x, y );
            }
            super.setFill ( Constants.PLAYER_FILL_COLOR );
            super.setStroke ( Constants.PLAYER_STROKE_COLOR );
            super.setStrokeWidth ( radius * 0.03 );

        } else if ( type.equals ( "Slow" ) ) {

            int sides = 5;
            double rotationOffset = Math.PI / 2;
            for ( int i = 0; i < sides; i++ ) {
                double angle = ( 2 * Math.PI * i / sides ) + rotationOffset;
                double x = radius * Math.cos ( angle );
                double y = radius * Math.sin ( angle );
                this.getPoints ( ).addAll ( x, y );
            }
            super.setFill ( Color.PURPLE );
            super.setStroke ( Color.web ( "#300030" ) );
            super.setStrokeWidth ( radius * 0.05 );

        } else if ( type.equals ( "Fast" ) ) {

            this.getPoints().addAll(
                    0.0, -radius,  // Gornji vrh
                    radius, 0.0,   // Desni vrh
                    0.0, radius,   // Donji vrh
                    -radius, 0.0   // Levi vrh
            );
            super.setFill ( Color.WHITE );
            super.setStroke ( Color.GREEN );
            super.setStrokeWidth ( radius * 0.1 );
        }

        this.position = new Translate ( this.centerX, this.centerY );
        super.getTransforms ( ).addAll ( this.position );
    }


    public Shape getVisualShape ( ) {
        if ( this.visualShape != null ) {
            this.visualShape.getTransforms ( ).setAll ( this.position );
        }
        return this.visualShape;
    }

    public void update ( double dt, double speed, Input input, List<Rectangle> walls, List<Rectangle> animatedWalls ) {
        double dx = 0;
        double dy = 0;

        if ( input.left ( ) )  { dx -= speed * dt; }
        if ( input.right ( ) ) { dx += speed * dt; }
        if ( input.up ( ) )    { dy -= speed * dt; }
        if ( input.down ( ) )  { dy += speed * dt; }

        if ( dx != 0 && dy != 0 ) {
            dx /= Math.sqrt ( 2 );
            dy /= Math.sqrt ( 2 );
        }

        this.centerX += dx;
        this.position.setX ( this.centerX );
        if ( hitsWall ( walls ) || hitsWall ( animatedWalls ) ) {
            this.centerX -= dx;
            this.position.setX ( this.centerX );
        }

        this.centerY += dy;
        this.position.setY ( this.centerY );
        if ( hitsWall ( walls ) || hitsWall ( animatedWalls ) ) {
            this.centerY -= dy;
            this.position.setY ( this.centerY );
        }
    }

    private boolean hitsWall ( List<Rectangle> walls ) {
        for ( Rectangle wall : walls ) {
            if ( overlaps ( wall ) ) return true;
        }
        return false;
    }

    public void resetPosition ( double x, double y ) {
        this.centerX = x;
        this.centerY = y;
        this.position.setX ( this.centerX );
        this.position.setY ( this.centerY );
    }

    private boolean overlaps ( Rectangle rectangle ) {
        double wallMinX = rectangle.getBoundsInParent ( ).getMinX ( );
        double wallMinY = rectangle.getBoundsInParent ( ).getMinY ( );

        double left  = wallMinX;
        double right = wallMinX + rectangle.getWidth ( );
        double up    = wallMinY;
        double down  = wallMinY + rectangle.getHeight ( );

        double closestX = Math.max ( left, Math.min ( this.centerX, right ) );
        double closestY = Math.max ( up, Math.min ( this.centerY, down ) );

        double dx = this.centerX - closestX;
        double dy = this.centerY - closestY;

        return dx * dx + dy * dy <= this.radius * this.radius;
    }

    public boolean touches ( Rectangle goal ) {
        double goalMinX = goal.getBoundsInParent ( ).getMinX ( );
        double goalMinY = goal.getBoundsInParent ( ).getMinY ( );

        double left  = goalMinX;
        double right = goalMinX + goal.getWidth ( );
        double up    = goalMinY;
        double down  = goalMinY + goal.getHeight ( );

        double closestX = Math.max ( left, Math.min ( this.centerX, right ) );
        double closestY = Math.max ( up, Math.min ( this.centerY, down ) );

        double dx = this.centerX - closestX;
        double dy = this.centerY - closestY;

        return dx * dx + dy * dy <= this.radius * this.radius;
    }

    public boolean touches ( Enemy enemy ) {
        return this.getBoundsInParent ( ).intersects ( enemy.getBoundsInParent ( ) );
    }

    public boolean touches ( Coin coin ) {
        return this.getBoundsInParent ( ).intersects ( coin.getBoundsInParent ( ) );
    }
}