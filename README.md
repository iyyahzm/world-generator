# World Generator (Java)

A procedurally generated 2D tile-based world you can explore in real time — every seed produces a different layout of rooms and connecting hallways, with a controllable avatar, collectible coins, and full save/load support so you can pick up exactly where you left off.

## Purpose

This project was built to:

- Design a non-trivial system from a mostly blank slate — there was no starter algorithm to fill in, just a rendering engine and a requirement to "build a world"
- Implement procedural generation that's genuinely random each run, while still being fully deterministic when replayed from the same seed
- Handle real-time keyboard interaction and persistent game state (via save files) without relying on wall-clock time, so the exact same sequence of keypresses always reproduces the exact same result
- Practice iterating on a design — the room/hallway generation approach here went through multiple complete rewrites before landing on something that reliably produced connected, non-overlapping rooms

## Key Features

- **Procedural world generation**: random number, size, and placement of rectangular rooms each run, connected by hallways (with turns) so every room is reachable, with walls automatically drawn around all floor tiles
- **Deterministic seeding**: the same seed always regenerates the identical world, and the same sequence of keypresses from that seed always produces the identical outcome
- **Avatar movement & interaction**: move around with `W`/`A`/`S`/`D`; walking into a wall does nothing (no error, no clipping through)
- **Coins & HUD**: collectible coins placed in rooms, a running coin count displayed on screen, and a live tile-description readout that follows your mouse cursor
- **Avatar switching**: press `C` to swap between two different avatar skins
- **Save & load**: press `:Q` at any time to save and quit; reloading (`L` from the main menu) restores the world to the exact state it was in, including the random generator's state — so exploration afterward continues seamlessly
- **Replayable input strings**: the entire game can be driven by a string of keypresses (e.g. `N543SWWWWAA`), which made this fully testable without a human at the keyboard

## How It Works

- `World` — owns all generation and game-state logic: a `Room` inner class tracks each room's tiles, `generateRooms`/`checkOverlap` place non-overlapping rectangular rooms, `generateHallways`/`connectRooms` link room centers with L-shaped corridors, and `generateWalls` surrounds every floor tile with a wall
- `Main` — the entry point: draws the menu, reads the seed digit by digit, then hands off to a game loop that alternates between reading keyboard input and re-rendering the frame
- `AutograderBuddy` — exposes `getWorldFromInput(String)`, which replays an entire input string (seed + moves + optional save/load) with no rendering, returning the resulting tile grid — this is what made the whole system testable and deterministic
- `TETile` / `TERenderer` / `Tileset` — the rendering layer: each tile is a character + color pair (no image assets required), and `TERenderer` draws the full grid plus a heads-up display each frame
- Persistence works by serializing the full input string (not the world object) to a `.txt` file — reloading just replays that string from scratch, which is what guarantees loaded games are pixel-identical to where you left off

## Tools & Skills Used

- Java (object-oriented design, custom classes with no starter algorithm to build on)
- Procedural/pseudo-random generation with seeded `Random`
- [StdDraw](https://algs4.cs.princeton.edu/code/) for real-time rendering and keyboard input
- File I/O for save/load persistence
- JUnit testing against deterministic, replayable input strings
- Iterative software design — multiple full rewrites of the core generation algorithm

## Files Included

```
src/
├── core/
│   ├── Main.java             <- entry point, menu, game loop
│   ├── World.java            <- world generation, movement, save/load logic
│   └── AutograderBuddy.java  <- headless entry point used for testing
├── tileengine/
│   ├── TETile.java           <- individual tile representation
│   ├── TERenderer.java       <- draws the tile grid + HUD each frame
│   └── Tileset.java          <- tile definitions (walls, floor, avatars, coins, etc.)
└── utils/
    ├── RandomUtils.java      <- seeded-randomness helpers
    └── FileUtils.java        <- save-file helpers

tests/
└── WorldGenTests.java        <- tests using replayable input strings
```

## Running It

Requires Java 17+ and [algs4](https://algs4.cs.princeton.edu/code/) on the classpath (this was originally built inside a preconfigured project). Run `core.Main`, then use the on-screen menu: `N` for a new world (enter a seed, then `S`), `L` to load your last save, `Q` to quit. Once in a world, move with `W`/`A`/`S`/`D`, switch avatars with `C`, and press `:Q` to save and quit.

## Author

Iyyah Zareef-Mustafa

## License

This project is licensed under the MIT License. See [LICENSE.txt](LICENSE.txt) for details.
