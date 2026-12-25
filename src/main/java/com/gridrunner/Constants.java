package com.gridrunner;

import javafx.scene.paint.Color;

public class Constants {

    public static final String[][] MAPS = {
            {

                    "####################",
                    "#S......A..........#",
                    "#.......A..........#",
                    "#...########....O..#",
                    "#...#......A.......#",
                    "#...#......A.......#",
                    "#AAA########AAAAAAA#",
                    "#..........A.......#",
                    "#..........A.......#",
                    "#..E..E.########AAA#",
                    "#E.....E#..........#",
                    "#AAAAAAA#..........#",
                    "#.......########E.E#",
                    "#............A...G.#",
                    "####################"
            },
            {

                    "####################",
                    "#S.................#",
                    "#.#####.##########.#",
                    "#.#...#.#........#.#",
                    "#.#.O.#.#...O....#.#",
                    "#.#...#.#........#.#",
                    "#T....#..........#T#",
                    "#.#####.########.#.#",
                    "#................#.#",
                    "#.##############.#.#",
                    "#T...............#T#",
                    "#.##############.#.#",
                    "#..................#",
                    "#######.############",
                    "######G.############"
            },
            {

                    "####################",
                    "#S.#......#.......##",
                    "#..#..O...#...O...##",
                    "#..#......#.......##",
                    "#....UUUU...DDDD...#",
                    "##...UUUU...DDDD...#",
                    "##..##############.#",
                    "##..#....O...O...#.#",
                    "##..#............#.#",
                    "#...#.UUUU...DDDD#.#",
                    "#T..#.UUUU...DDDD#T#",
                    "#...##############.#",
                    "#E................E#",
                    "#E................E#",
                    "##################G#"
            }
    };

    public static final int TILE_SIZE = 40;
    public static final int WINDOW_WIDTH  = 20 * TILE_SIZE;
    public static final int WINDOW_HEIGHT = 15 * TILE_SIZE;

    public static final Color BACKGROUND_COLOR    = Color.web("#c8c8c8");
    public static final Color START_COLOR         = Color.web("#88c8ff");
    public static final Color GOAL_COLOR          = Color.web("#44dd88");
    public static final Color WALL_FILL_COLOR     = Color.web("#334466");
    public static final Color WALL_STROKE_COLOR   = Color.web("#223355");
    public static final Color PLAYER_STROKE_COLOR = Color.web("#1133aa");
    public static final Color PLAYER_FILL_COLOR   = Color.web("#2255cc");


    public static final double SPEED_FAST = 220.0;
    public static final double SPEED_MEDIUM = 150.0;
    public static final double SPEED_SLOW = 90.0;

    public static final int LIVES_FAST = 2;
    public static final int LIVES_MEDIUM = 3;
    public static final int LIVES_SLOW = 5;

    public static final Color ACCELERATION_ZONE_COLOR = Color.LIGHTGREEN;
    public static final Color DECELERATION_ZONE_COLOR = Color.LIGHTCORAL;

    public static final double PLAYER_RADIUS = 15.0;
}