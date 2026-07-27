package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TETile;
import tileengine.Tileset;
import utils.FileUtils;

import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

public class World {

    private class Room {
        int xCoordinate, yCoordinate;
        int width, height;
        HashSet<Point> points;
        public Room(int x, int y, int w, int h) {
            xCoordinate = x;
            yCoordinate = y;
            width = w;
            height = h;
            points = new HashSet<>();
            for (int i = x; i < x + w; i++) {
                for (int j = y; j < y + h; j++) {
                    Point p = new Point(i, j);
                    points.add(p);
                }
            }
        }

        public Point getCenter() {
            Point[] p = points.toArray(new Point[points.size()]);
            return p[p.length / 2];
        }

        public Point getRandom(Random r) {
            Point[] ps = points.toArray(new Point[0]);
            return ps[r.nextInt(ps.length)];
        }

    }

    private Random random;
    private int width, height;
    private List<Room> rooms;
    private final int MINROOMS = 10;
    private final int MAXROOMS = 25;
    private final int MAXROOMSIZE = 17;
    private final int MINROOMSIZE = 5;
    TETile[][] output;

    int playerX, playerY;

    private TETile prevTile;
    private TETile currentAvatar;

    String input;

    private int playerCoins;


    // build your own world!
    public World(long seed, int w, int h) {
        width = w;
        height = h;
        random = new Random(seed);
        rooms = new ArrayList<>();
    }

    public World(String input, int w, int h) {
        width = w;
        height = h;
        this.input = input;
    }

    public TETile[][] generateWorld() {
        output = new TETile[width][height];

        generateRooms();


        for (Room r : rooms) {
            for (Point p: r.points) {
                output[(int) (p.getX())][(int) p.getY()] = Tileset.FLOOR;
            }
        }

        generateHallways();

        generateWalls();

        initiatePLayerAndCoins();
        return output;
    }
    private void generateRooms() {
        int numRooms = random.nextInt(MAXROOMS - MINROOMS) + MINROOMS;
        int overlappedRooms = 0;

        for (int n = 0; n < numRooms; n++) {
            int roomWidth = random.nextInt(MAXROOMSIZE - MINROOMSIZE) + MINROOMSIZE;
            int roomHeight = random.nextInt(MAXROOMSIZE - MINROOMSIZE) + MINROOMSIZE;

            int x = random.nextInt(width - roomWidth - 4) + 2;
            int y = random.nextInt(height - roomHeight - 4) + 2;

            Room r = new Room(x, y, roomWidth, roomHeight);
            Room overlap = checkOverlap(r);
            if (overlap != null) {
                while (overlap != null && overlappedRooms < numRooms - 4) {
                    overlap.points.addAll(r.points);
                    rooms.remove(r);
                    r = overlap;
                    overlap = checkOverlap(overlap);
                }
            } else {
                rooms.add(r);
            }
        }
    }

    private Room checkOverlap(Room newRoom) {
        for (Room oldRoom : rooms) {
            if (!oldRoom.equals(newRoom)) {
                for (Point p: oldRoom.points) {
                    Point left = new Point((int) p.getX() - 1, (int) p.getY());
                    Point right = new Point((int) p.getX() + 1, (int) p.getY());
                    Point top = new Point((int) p.getX(), (int) p.getY() + 1);
                    Point bottom = new Point((int) p.getX(), (int) p.getY() - 1);
                    boolean checkLR = newRoom.points.contains(left) || newRoom.points.contains(right);
                    boolean checkTB = newRoom.points.contains(top) || newRoom.points.contains(bottom);
                    if (newRoom.points.contains(p) || checkLR || checkTB) {
                        return oldRoom;
                    }
                }
            }
        }

        return null;
    }

    private void generateHallways() {
        for (int i = 0; i < rooms.size() - 1; i++) {
            Room room1 = rooms.get(i);
            Room room2 = rooms.get(i + 1);

            connectRooms(room1, room2);
        }
    }

    private void connectRooms(Room room1, Room room2) {
        Point center1 = room1.getCenter();
        Point center2 = room2.getCenter();

        int x = (int) center1.getX();
        int y = (int) center1.getY();

        while (x != (int) center2.getX()) {
            output[x][y] = Tileset.FLOOR;

            if (x > (int) center2.getX()) {
                x--;
            } else {
                x++;
            }
        }

        while (y != (int) center2.getY()) {
            output[x][y] = Tileset.FLOOR;

            if (y > (int) center2.getY()) {
                y--;
            } else {
                y++;
            }
        }
    }

    private void generateWalls() {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (output[i][j] != Tileset.FLOOR) {
                    if (i - 1 >= 0 && output[i - 1][j] == Tileset.FLOOR) {
                        output[i][j] = Tileset.WALL;
                    } else if (i + 1 < width && output[i + 1][j] == Tileset.FLOOR) {
                        output[i][j] = Tileset.WALL;
                    } else if (j - 1 >= 0 && output[i][j - 1] == Tileset.FLOOR) {
                        output[i][j] = Tileset.WALL;
                    } else if (j + 1 < height && output[i][j + 1] == Tileset.FLOOR) {
                        output[i][j] = Tileset.WALL;
                    } else if (i + 1 < width && j + 1 < height && output[i + 1][j + 1] == Tileset.FLOOR) {
                        output[i][j] = Tileset.WALL;
                    } else if (i + 1 < width && j - 1 >= 0 && output[i + 1][j - 1] == Tileset.FLOOR) {
                        output[i][j] = Tileset.WALL;
                    } else if (i - 1 >= 0 && j + 1 < height && output[i - 1][j + 1] == Tileset.FLOOR) {
                        output[i][j] = Tileset.WALL;
                    } else if (i - 1 >= 0 && j - 1 >= 0  && output[i - 1][j - 1] == Tileset.FLOOR) {
                        output[i][j] = Tileset.WALL;
                    } else {
                        output[i][j] = Tileset.NOTHING;
                    }

                }
            }
        }
    }

    private void initiatePLayerAndCoins() {
        currentAvatar = Tileset.PLAYERONE; //i; //i

        playerX = (int) this.getPlayerPosition().getX();
        playerY = (int) this.getPlayerPosition().getY();
        prevTile = output[playerX][playerY];
        playerCoins = 0;
        for (int i = 0; i < 5; i++) {
            if (rooms.size() > i) {
                Point c = rooms.get(i).getCenter();
                int x = (int) c.getX();
                int y = (int) c.getY();
                output[x][y] = Tileset.COIN;
            }
        }
        output[playerX][playerY] = currentAvatar; //i / Tileset.AVATAR;
    }

    public void move(TETile[][] map, int deltaX, int deltaY) {
        TETile step = map[playerX + deltaX][playerY + deltaY];
        if (step == Tileset.FLOOR) {
            map[playerX][playerY] = prevTile;
            prevTile = map[playerX + deltaX][playerY + deltaY];
            playerX += deltaX;
            playerY += deltaY;
            map[playerX][playerY] = currentAvatar;
        } else if (step == Tileset.COIN) {
            map[playerX][playerY] = prevTile;
            prevTile = Tileset.FLOOR;
            playerX += deltaX;
            playerY += deltaY;
            map[playerX][playerY] = currentAvatar;
            playerCoins++;
        }

    }
    private Point getPlayerPosition() {
        return rooms.get(0).getCenter();
    }

    public TETile[][] recreateWorld() {
        int startIndex = -1, endIndex = -1;
        long seed = 0;
        String reliveInput = "";
        int pos = 0;
        while (pos < input.length()) {
            reliveInput += input.charAt(pos);
            if (input.charAt(pos) == 'n') {
                startIndex = pos + 1;
            }
            if (input.charAt(pos) == 's' && startIndex != -1) {
                endIndex = pos;
                seed = Long.parseLong(input.substring(startIndex, endIndex));
                break;
            }

            if (input.charAt(pos) == 'l' && startIndex == -1) {
                if (!FileUtils.fileExists("SaveFile.txt")) {
                    Main.createFile();
                }

                String filePath = "SaveFile.txt";
                StringBuilder content = new StringBuilder();

                try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        content.append(line).append("\n");
                    }
                    System.out.println("File read successfully!" + filePath);
                } catch (IOException e) {
                    System.err.println("Error reading file: " + e.getMessage());
                }

                this.input = content.toString() + input;
                reliveInput = "";
                pos = 0;
            } else {
                pos++;
            }
        }

        random = new Random(seed);
        rooms = new ArrayList<>();

        output = generateWorld();

        String movement = input.substring(endIndex + 1);
        for (int i = 0; i < movement.length(); i++) {
            char moveInput = movement.charAt(i);
            reliveInput += moveInput;
            if (moveInput == 'w') {
                move(output, 0, 1);
            } else if (moveInput == 'a') {
                move(output, -1, 0);
            } else if (moveInput == 's') {
                move(output, 0, -1);
            } else if (moveInput == 'd') {
                move(output, 1, 0);
            } else if (moveInput == 'c') {
                switchAvatar(output);
            } else if (reliveInput.substring(reliveInput.length() - 2).equals(":Q")) {
                Main.saveGame(reliveInput);
            } else if (reliveInput.substring(reliveInput.length() - 2).equals(":q")) {
                Main.saveGame(reliveInput);
            }
        }
        return output;
    }

    public void displayHUD(TETile[][] map) {
        //Left side, the mouse hovering feature
        String description = map[(int) StdDraw.mouseX()][(int) StdDraw.mouseY()].description();
        if (description.equals("nothing")) {
            map[2][map[0].length - 1] = Tileset.SPECIALNOTHING;
        } else {
            map[2][map[0].length - 1] = map[(int) StdDraw.mouseX()][(int) StdDraw.mouseY()];
        }
        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.textLeft(0.5, map[0].length - 0.5, "👉");
        StdDraw.textLeft(3.2, map[0].length - 0.5, description);


        //Right side -> amount of coins
        for (int i = 1; i <= playerCoins; i++) {
            map[map.length - i][map[0].length - 1] = Tileset.COIN;
        }
    }


    public void switchAvatar(TETile[][] map) {
        if (currentAvatar == Tileset.PLAYERONE) {
            setCurrentAvatar(Tileset.PLAYERTWO);
        } else if (currentAvatar == Tileset.PLAYERTWO) {
            setCurrentAvatar(Tileset.PLAYERONE);
        }
        map[playerX][playerY] = currentAvatar;
    }
    public TETile getCurrentAvatar() {
        return currentAvatar;
    }

    public void setCurrentAvatar(TETile newAvatar) {
        currentAvatar = newAvatar;
    }

}
