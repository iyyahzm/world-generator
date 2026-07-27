import core.AutograderBuddy;
import edu.princeton.cs.algs4.StdDraw;
import org.junit.jupiter.api.Test;
import tileengine.TERenderer;
import tileengine.TETile;

public class WorldGenTests {
    @Test
    public void basicTest() {
        // put different seeds here to test different worlds
        TETile[][] tiles = AutograderBuddy.getWorldFromInput("n1234567890123456789s");

        TERenderer ter = new TERenderer();
        ter.initialize(tiles.length, tiles[0].length);
        ter.renderFrame(tiles);
        StdDraw.pause(5000); // pause for 5 seconds so you can see the output
    }

    @Test
    public void basicInteractivityTest() {
        // TODO: write a test that uses an input like "n123swasdwasd"
    }

    @Test
    public void basicSaveTest() {
        // TODO: write a test that calls getWorldFromInput twice, with "n123swasd:q" and with "lwasd"
        TETile[][] tiles = AutograderBuddy.getWorldFromInput("\"n1392967723524655428sddsaawws:q\\n\"");

        TETile[][] tiles2 = AutograderBuddy.getWorldFromInput("laddw");

        TETile[][] tiles3 = AutograderBuddy.getWorldFromInput("n1392967723524655428sddsaawwsaddw");

        TERenderer ter2 = new TERenderer();

        TERenderer ter = new TERenderer();
        ter.initialize(tiles2.length, tiles2[0].length);
        ter.renderFrame(tiles2);
        StdDraw.pause(3000);
        ter2.initialize(tiles3.length, tiles3[0].length);
        ter2.renderFrame(tiles3);
        StdDraw.pause(3000);

        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[0].length; j++) {
                if (tiles[i][j] != tiles2[i][j]) {
                    System.out.println(i + " " + j);
                }
            }
        }
        if (tiles2.equals(tiles3)) {
            System.out.println("They are the same");
        } else {
            System.out.println("They are not the same");
        }
    }

    @Test
    public void basicSaveTest2() {
        // TODO: write a test that calls getWorldFromInput twice, with "n123swasd:q" and with "lwasd"
        TETile[][] tiles2 = AutograderBuddy.getWorldFromInput("laddw");

        TERenderer ter2 = new TERenderer();
        ter2.initialize(tiles2.length, tiles2[0].length);
        ter2.renderFrame(tiles2);
        StdDraw.pause(10000);
    }
}
