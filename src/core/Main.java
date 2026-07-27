package core;

import edu.princeton.cs.algs4.StdDraw;

import java.awt.*;
import java.io.*;

import tileengine.TERenderer;
import tileengine.TETile;
import utils.FileUtils;

public class Main {

    private long seed;
    private World world;
    private TETile[][] map;
    private final TERenderer ter = new TERenderer();
    private final int WIDTH = 100;
    private final int HEIGHT = 50;

    private String saveInput;


    public static void main(String[] args) {
        Main m = new Main();
        m.startup();
    }

    private void startup() {
        drawMainMenu();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char userChoice = StdDraw.nextKeyTyped();
                saveInput += userChoice;
                if (userChoice == 'n') {
                    drawEnterSeedMenu();
                    playGame();
                } else if (userChoice == 'q') {
                    System.exit(0);
                } else if (userChoice == 'l') {
                    loadGame();
                    playGame();
                }
            }
        }
    }

    public static void saveGame(String s) {
        //save to saveFile.txt


        if (!FileUtils.fileExists("SaveFile.txt")) {
            createFile();
        }

        String filePath = "SaveFile.txt";


        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(s);
            System.out.println("Game saved successfully! " + filePath);
        } catch (IOException e) {
            System.err.println("Error saving game: " + e.getMessage());
        }
    }

    public static void createFile() {
        try {
            File myFile = new File("SaveFile.txt");
            if (myFile.createNewFile()) {
                System.out.println("File created: " + myFile.getName());
            } else {
                System.out.println("File already exists.");
            }
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    public void loadGame() {

        if (!FileUtils.fileExists("SaveFile.txt")) {
            createFile();
        }

        String filePath = "SaveFile.txt";
        StringBuilder content = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(new File(filePath)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            System.out.println("File read successfully!" + filePath);
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }

        saveInput = content.toString();
        world = new World(saveInput, WIDTH, HEIGHT);
        map = world.recreateWorld();

        //        generateWorld
        //        while ( boolean progressSaved = true){ // continues game
        //            updateMap(); //updates players position based on which key they pressed
        //            renderMap(); //visualizes the game
        //        }
        //        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream())) {
        //            seed = progressSaved.getSeed(); //get info from world loaded to update game status.
        //            map = progressSaved.generateWorld(); // reset game map
        //            ter.initialize(); //input initial size of frame
        //            ter.renderFrame(map); //
        //            playerX = (int) world.getPlayerPosition().getX(); //get position of x
        //            playerY = (int) world.getPlayerPosition().getY(); //get position of y
        //        }
        //
        //    }
        //
        //    if (continueGame != true) {
        //        System.exit();
    }


    private static void drawMainMenu() {
        StdDraw.clear(StdDraw.BLACK);
        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.text(0.5, 0.7, "CS61B GAME");
        StdDraw.text(0.5, 0.5, "New Game (N)");
        StdDraw.text(0.5, 0.45, "Load Game (L)");
        StdDraw.text(0.5, 0.4, "Quit (Q)");
    }

    private void drawEnterSeedMenu() {
        StdDraw.clear(StdDraw.BLACK);
        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.text(0.5, 0.7, "Enter World Seed!");

        double x = 0.3;
        double y = 0.5;
        char s = 'n';
        seed = 0;
        while (s != 's') {
            if (StdDraw.hasNextKeyTyped()) {
                s = StdDraw.nextKeyTyped();
                saveInput += s;

                if (s != 's' && Character.isDigit(s)) {
                    seed = (seed * 10) + Long.parseLong("" + s);
                }
                StdDraw.setPenColor(StdDraw.WHITE);
                StdDraw.text(x, y, "" + s);
                x += 0.02;
            }
        }

        world = new World(seed, WIDTH, HEIGHT);
        map = world.generateWorld();
    }

    public void playGame() {
        ter.initialize(100, 50);
        ter.renderFrame(map);

        while (true) {
            updateMap();
            renderMap();
        }
    }

    private void renderMap() {
        StdDraw.clear(Color.BLACK);
        ter.drawMap(map);
        world.displayHUD(map);
        StdDraw.show();
    }

    private void updateMap() {
        world.displayHUD(map);
        if (StdDraw.hasNextKeyTyped()) {
            char input = StdDraw.nextKeyTyped();
            saveInput += input;
            if (input == 'w') {
                world.move(map, 0, 1);
            } else if (input == 'a') {
                world.move(map, -1, 0);
            } else if (input == 's') {
                world.move(map, 0, -1);
            } else if (input == 'd') {
                world.move(map, 1, 0);
            } else if (input == 'c') {
                world.switchAvatar(map);
            } else if (saveInput.substring(saveInput.length() - 2).equals(":q")) {
                saveGame(saveInput);
                System.exit(0);
            } else if (saveInput.substring(saveInput.length() - 2).equals(":Q")) {
                saveGame(saveInput);
                System.exit(0);
            }
        }
    }

    public Main() {
        saveInput = "";
    }
}
