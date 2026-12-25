package com.gridrunner;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.QuadCurveTo;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main extends Application {


    private int selectedMapIndex = 0;
    private String playerType = "Medium";
    private double baseSpeed = Constants.SPEED_MEDIUM;
    private int maxLives = Constants.LIVES_MEDIUM;


    private int lives = 3;
    private int score = 0;
    private double elapsedTime = 0;
    private boolean isGameOver = false;


    private boolean isShielded = false;
    private double shieldTimer = 0.0;
    private Circle shieldVisualCircle;


    private double heartSpawnTimer = 0;
    private double shieldSpawnTimer = 0;


    private Group root;
    private Group heartsGroup;
    private Label scoreLabel;
    private Label timerLabel;
    private Label endMessageLabel;
    private List<Coin> coins = new ArrayList<>();
    private List<Path> fieldHearts = new ArrayList<>();
    private List<ShieldToken> fieldShields = new ArrayList<>();
    @Override
    public void start(Stage stage) {

        VBox menuRoot = new VBox(20);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setStyle("-content-background-color: #334466; -fx-background-color: #e0e0e0;");

        Label titleLabel = new Label("GRID RUNNER - SELEKCIJA");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));


        Label playerLabel = new Label("Izaberite klasu igrača:");
        playerLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 16));
        HBox playerBox = new HBox(15);
        playerBox.setAlignment(Pos.CENTER);
        Button btnFast = new Button("BRZI (Brzina: 220, Životi: 2)");
        Button btnMed = new Button("BALANSIRAN (Brzina: 150, Životi: 3)");
        Button btnSlow = new Button("SPORI (Brzina: 90, Životi: 5)");


        btnMed.setStyle("-fx-background-color: #44dd88; -fx-font-weight: bold;");

        btnFast.setOnAction(e -> {
            playerType = "Fast"; baseSpeed = Constants.SPEED_FAST; maxLives = Constants.LIVES_FAST;
            btnFast.setStyle("-fx-background-color: #44dd88; -fx-font-weight: bold;");
            btnMed.setStyle(""); btnSlow.setStyle("");
        });
        btnMed.setOnAction(e -> {
            playerType = "Medium"; baseSpeed = Constants.SPEED_MEDIUM; maxLives = Constants.LIVES_MEDIUM;
            btnMed.setStyle("-fx-background-color: #44dd88; -fx-font-weight: bold;");
            btnFast.setStyle(""); btnSlow.setStyle("");
        });
        btnSlow.setOnAction(e -> {
            playerType = "Slow"; baseSpeed = Constants.SPEED_SLOW; maxLives = Constants.LIVES_SLOW;
            btnSlow.setStyle("-fx-background-color: #44dd88; -fx-font-weight: bold;");
            btnFast.setStyle(""); btnMed.setStyle("");
        });
        playerBox.getChildren().addAll(btnFast, btnMed, btnSlow);


        Label terrainLabel = new Label("Izaberite teren:");
        terrainLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 16));
        HBox terrainBox = new HBox(15);
        terrainBox.setAlignment(Pos.CENTER);
        Button btnT1 = new Button("Teren 1 (Standardni)");
        Button btnT2 = new Button("Teren 2 (Modifikatori brzine + Top)");
        Button btnT3 = new Button("Teren 3 (Kombinovani Haos)");
        btnT1.setStyle("-fx-background-color: #88c8ff; -fx-font-weight: bold;");

        btnT1.setOnAction(e -> { selectedMapIndex = 0; btnT1.setStyle("-fx-background-color: #88c8ff; -fx-font-weight: bold; btnT2.setStyle(''); btnT3.setStyle('');"); btnT2.setStyle(""); btnT3.setStyle(""); });
        btnT2.setOnAction(e -> { selectedMapIndex = 1; btnT2.setStyle("-fx-background-color: #88c8ff; -fx-font-weight: bold;"); btnT1.setStyle(""); btnT3.setStyle(""); });
        btnT3.setOnAction(e -> { selectedMapIndex = 2; btnT3.setStyle("-fx-background-color: #88c8ff; -fx-font-weight: bold;"); btnT1.setStyle(""); btnT2.setStyle(""); });
        terrainBox.getChildren().addAll(btnT1, btnT2, btnT3);


        Button btnStart = new Button("ZAPOČNI IGRU");
        btnStart.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        btnStart.setStyle("-fx-background-color: #ff5555; -fx-text-fill: white; -fx-padding: 10 30 10 30;");
        btnStart.setOnAction(e -> runGame(stage));

        menuRoot.getChildren().addAll(titleLabel, playerLabel, playerBox, terrainLabel, terrainBox, btnStart);
        Scene menuScene = new Scene(menuRoot, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        stage.setTitle("GridRunner - Selecija");
        stage.setScene(menuScene);
        stage.show();
    }


    private void runGame(Stage stage) {
        root = new Group();
        Input input = new Input();
        lives = maxLives;


        Level level = new Level(
                Constants.MAPS[selectedMapIndex],
                Constants.TILE_SIZE,
                Constants.WALL_FILL_COLOR,
                Constants.WALL_STROKE_COLOR,
                Constants.START_COLOR,
                Constants.GOAL_COLOR
        );
        root.getChildren().add(level);

        generateCoins(level);


        Player player = new Player(
                Constants.PLAYER_RADIUS,
                level.getStartX() + Constants.TILE_SIZE / 2. - Constants.PLAYER_RADIUS,
                level.getStartY() + Constants.TILE_SIZE / 2. - Constants.PLAYER_RADIUS,
                playerType
        );
        root.getChildren().add(player);


        if (player.getVisualShape() != null) {
            root.getChildren().add(player.getVisualShape());
        }


        shieldVisualCircle = new Circle(Constants.PLAYER_RADIUS + 5);
        shieldVisualCircle.setFill(Color.TRANSPARENT);
        shieldVisualCircle.setStroke(Color.DODGERBLUE);
        shieldVisualCircle.setStrokeWidth(3);
        shieldVisualCircle.setVisible(false);
        root.getChildren().add(shieldVisualCircle);


        scoreLabel = new Label("Score: 0");
        scoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        scoreLabel.setLayoutX(15); scoreLabel.setLayoutY(10);
        root.getChildren().add(scoreLabel);

        timerLabel = new Label("Time: 0.0s");
        timerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        timerLabel.setLayoutX((Constants.WINDOW_WIDTH / 2.0) - 50); timerLabel.setLayoutY(10);
        root.getChildren().add(timerLabel);

        heartsGroup = new Group();
        updateHeartsUI();
        root.getChildren().add(heartsGroup);

        endMessageLabel = new Label("");
        endMessageLabel.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        endMessageLabel.setLayoutY((Constants.WINDOW_HEIGHT / 2.0) - 30);
        endMessageLabel.setVisible(false);
        root.getChildren().add(endMessageLabel);

        Scene scene = new Scene(root, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        scene.setFill(Constants.BACKGROUND_COLOR);
        scene.setOnKeyPressed(input::keyPressed);
        scene.setOnKeyReleased(input::keyReleased);

        Random rand = new Random();

        AnimationTimer timer = new AnimationTimer() {
            private double last;
            @Override
            public void handle(long now) {
                if (this.last == 0) { this.last = now; }
                double dt = (now - this.last) / 10e8;
                this.last = now;

                if (isGameOver) return;

                elapsedTime += dt;
                timerLabel.setText(String.format("Time: %.1fs", elapsedTime));


                if (isShielded) {
                    shieldTimer -= dt;

                    shieldVisualCircle.setCenterX(player.getBoundsInParent().getMinX() + Constants.PLAYER_RADIUS);
                    shieldVisualCircle.setCenterY(player.getBoundsInParent().getMinY() + Constants.PLAYER_RADIUS);
                    if (shieldTimer <= 0) {
                        isShielded = false;
                        shieldVisualCircle.setVisible(false);
                    }
                }


                for (Enemy enemy : level.getEnemies()) { enemy.update(dt); }
                for (Cannon cannon : level.getCannons()) { cannon.update(dt, root); }


                javafx.scene.shape.Rectangle goal = level.getGoal();
                double goalLeft   = goal.getBoundsInParent().getMinX();
                double goalRight  = goalLeft + goal.getWidth();
                double goalUp     = goal.getBoundsInParent().getMinY();
                double goalDown   = goalUp + goal.getHeight();


                double pCenterX = player.getBoundsInParent().getMinX() + Constants.PLAYER_RADIUS;
                double pCenterY = player.getBoundsInParent().getMinY() + Constants.PLAYER_RADIUS;
                double pRadius  = Constants.PLAYER_RADIUS;


                boolean isFullyInside = (pCenterX - pRadius >= goalLeft) &&
                        (pCenterX + pRadius <= goalRight) &&
                        (pCenterY - pRadius >= goalUp) &&
                        (pCenterY + pRadius <= goalDown);

                if (isFullyInside) {
                    endGame("You Win!", Color.GREEN);
                    return;
                }
                if (input.reset()) { resetPlayerToStart(player, level); }


                double currentSpeed = baseSpeed;
                for (Rectangle zone : level.getSpeedUpZones()) {
                    if (player.getBoundsInParent().intersects(zone.getBoundsInParent())) { currentSpeed *= 1.5; }
                }
                for (Rectangle zone : level.getSlowDownZones()) {
                    if (player.getBoundsInParent().intersects(zone.getBoundsInParent())) { currentSpeed *= 0.6; }
                }


                if (!isShielded) {

                    for (Enemy enemy : level.getEnemies()) {
                        if (player.touches(enemy)) { handlePlayerDeath(player, level); break; }
                    }

                    for (Obstacle obstacle : level.getObstacles()) {
                        if (javafx.scene.shape.Shape.intersect(player, obstacle.getUpperBar()).getBoundsInLocal().getWidth() > 0 ||
                                javafx.scene.shape.Shape.intersect(player, obstacle.getLowerBar()).getBoundsInLocal().getWidth() > 0 ||
                                javafx.scene.shape.Shape.intersect(player, obstacle.getDiamond()).getBoundsInLocal().getWidth() > 0) {
                            handlePlayerDeath(player, level);
                            break;
                        }
                    }
                }


                for (Cannon cannon : level.getCannons()) {
                    for (Circle projectile : cannon.getProjectiles()) {
                        if (player.getBoundsInParent().intersects(projectile.getBoundsInParent())) {
                            endGame("Game Over", Color.RED);
                            return;
                        }
                    }
                }


                for (int i = coins.size() - 1; i >= 0; i--) {
                    if (player.touches(coins.get(i))) {
                        root.getChildren().remove(coins.get(i)); coins.remove(i);
                        score += 10; scoreLabel.setText("Score: " + score);
                    }
                }


                heartSpawnTimer += dt;
                if (heartSpawnTimer >= 8.0) { // Na svakih 8 sekundi šansa za srce
                    heartSpawnTimer = 0;
                    spawnItemOnField(level, "Heart");
                }
                for (int i = fieldHearts.size() - 1; i >= 0; i--) {
                    Path h = fieldHearts.get(i);
                    if (player.getBoundsInParent().intersects(h.getBoundsInParent())) {
                        root.getChildren().remove(h); fieldHearts.remove(i);
                        if (lives < maxLives) { lives++; updateHeartsUI(); }
                    }
                }


                shieldSpawnTimer += dt;
                if (shieldSpawnTimer >= 14.0) {
                    shieldSpawnTimer = 0;
                    spawnItemOnField(level, "Shield");
                }
                for (int i = fieldShields.size() - 1; i >= 0; i--) {
                    ShieldToken s = fieldShields.get(i);
                    if (player.getBoundsInParent().intersects(s.getBoundsInParent())) {
                        root.getChildren().remove(s); fieldShields.remove(i);
                        isShielded = true;
                        shieldTimer = 5.0;
                        shieldVisualCircle.setVisible(true);
                    }
                }

                player.update(dt, currentSpeed, input, level.getWalls(), level.getAnimatedWalls());
            }
        };
        timer.start();

        stage.setScene(scene);
        stage.setResizable(false);
    }

    private void resetPlayerToStart(Player player, Level level) {
        player.resetPosition(level.getStartX() + Constants.TILE_SIZE / 2., level.getStartY() + Constants.TILE_SIZE / 2.);
    }

    private void handlePlayerDeath(Player player, Level level) {
        lives--; updateHeartsUI();
        if (lives <= 0) { endGame("Game Over", Color.RED); }
        else { resetPlayerToStart(player, level); }
    }

    private void updateHeartsUI() {
        heartsGroup.getChildren().clear();
        double startX = Constants.WINDOW_WIDTH - 30;
        for (int i = 0; i < lives; i++) {
            Path heart = createHeartShape();
            heart.setFill(Color.RED); heart.setStroke(Color.DARKRED);
            heart.setLayoutX(startX - (i * 25)); heart.setLayoutY(15);
            heartsGroup.getChildren().add(heart);
        }
    }

    private Path createHeartShape() {
        Path path = new Path();
        MoveTo moveTo = new MoveTo(0, 10);
        QuadCurveTo leftCurve1 = new QuadCurveTo(-10, -5, -5, -10);
        QuadCurveTo leftCurve2 = new QuadCurveTo(0, -10, 0, -3);
        QuadCurveTo rightCurve1 = new QuadCurveTo(0, -10, 5, -10);
        QuadCurveTo rightCurve2 = new QuadCurveTo(10, -5, 0, 10);
        path.getElements().addAll(moveTo, leftCurve1, leftCurve2, rightCurve1, rightCurve2);
        return path;
    }


    private void spawnItemOnField(Level level, String type) {
        Random rand = new Random();
        List<int[]> freeSpots = new ArrayList<>();
        String[] map = Constants.MAPS[selectedMapIndex];
        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < map[r].length(); c++) {
                if (map[r].charAt(c) == '.') freeSpots.add(new int[]{r, c});
            }
        }
        if (!freeSpots.isEmpty()) {
            int[] spot = freeSpots.get(rand.nextInt(freeSpots.size()));
            double x = spot[1] * Constants.TILE_SIZE + Constants.TILE_SIZE / 2.0;
            double y = spot[0] * Constants.TILE_SIZE + Constants.TILE_SIZE / 2.0;

            if (type.equals("Heart")) {
                Path heart = createHeartShape();
                heart.setFill(Color.RED); heart.setStroke(Color.DARKRED);
                heart.setLayoutX(x); heart.setLayoutY(y - 5);
                fieldHearts.add(heart);
                root.getChildren().add(heart);
            } else if (type.equals("Shield")) {
                ShieldToken shield = new ShieldToken(x, y, Constants.TILE_SIZE * 0.25);
                fieldShields.add(shield);
                root.getChildren().add(shield);
            }
        }
    }

    private void generateCoins(Level level) {
        Random random = new Random();
        List<int[]> freeSpots = new ArrayList<>();
        String[] map = Constants.MAPS[selectedMapIndex];
        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < map[r].length(); c++) {
                if (map[r].charAt(c) == '.') freeSpots.add(new int[]{r, c});
            }
        }
        int spawned = 0;
        while (spawned < 6 && !freeSpots.isEmpty()) {
            int[] spot = freeSpots.remove(random.nextInt(freeSpots.size()));
            double x = spot[1] * Constants.TILE_SIZE + Constants.TILE_SIZE / 2.0;
            double y = spot[0] * Constants.TILE_SIZE + Constants.TILE_SIZE / 2.0;
            Coin coin = new Coin(Constants.TILE_SIZE * 0.2, x, y);
            coins.add(coin); root.getChildren().add(coin);
            spawned++;
        }
    }

    private void endGame(String message, Color color) {
        isGameOver = true;
        endMessageLabel.setText(message);
        endMessageLabel.setTextFill(color);
        endMessageLabel.setLayoutX((Constants.WINDOW_WIDTH / 2.0) - (message.equals("You Win!") ? 100 : 130));
        endMessageLabel.setVisible(true);
    }

    public static void main(String[] args) { launch(args); }
}