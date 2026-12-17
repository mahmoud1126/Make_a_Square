# Make a Square — Multi-Threaded Puzzle Solver

A Java multi-threaded solver and Swing visualizer for the **4×4 Make a Square** polyomino tiling puzzle, partitioning backtracking search across parallel worker threads by piece rotation.

## Screenshots

| Live Parallel Thread Search | Completed Search & Solutions Output |
| :---: | :---: |
| ![Make a Square — Live Solving](assets/live-solving.png) | ![Make a Square — Solutions Found](assets/solutions-output.png) |

## What's Inside

- **Rotation-partitioned concurrency (`ThreadManager.java`)**: Spawns one worker thread per unique `90°` rotation of an anchor piece (`1` to `4` threads depending on piece symmetry), exploring disjoint placement branches in parallel.
- **Backtracking puzzle engine (`Solver.java`)**: Prunes invalid inputs early when solid cells do not sum to `16`, checks boundary and overlap constraints on a `4x4` grid, and supports cooperative cancellation via thread interruption.
- **Unique rotation hashing (`Piece.java`)**: Generates `90°` clockwise matrix transformations and deduplicates symmetric orientations (such as `O`, `I`, `S`, and `Z` pieces) using canonical shape keys (`rows x cols:bits`) before spawning threads.
- **Thread-safe solution aggregation**: Isolates per-thread board state during search to eliminate lock contention, then merges and deduplicates completed `4x4` boards inside a `synchronized` block backed by a `HashSet<String>`.
- **Real-time Swing GUI (`MainWindow.java`, `BoardPanel.java`)**: Dynamically creates a color-coded `4x4` board panel for each active worker thread, dispatches live step snapshots safely onto the Swing Event Dispatch Thread (`SwingUtilities.invokeLater`), and supports interactive tetromino spinners as well as `.txt` puzzle files.

## Project Structure

```text
.
├── assets/                          # GUI screenshots for the README
├── samples/                         # Sample .txt puzzle inputs (solvable & unsolvable cases)
├── src/main/java/app/
│   ├── Main.java                    # Application entry point on the Swing EDT
│   ├── MainWindow.java              # Top controls, .txt file loader, thread boards, and output view
│   ├── BoardPanel.java              # Color-coded 4x4 Swing grid panel for a single worker thread
│   ├── ThreadManager.java           # Coordinator thread, worker lifecycle, join(), and deduplication
│   ├── Solver.java                  # Recursive 4x4 backtracking solver and ASCII board formatter
│   └── Piece.java                   # 2D binary piece matrix and unique 90° rotation generator
└── pom.xml                          # Maven build configuration (Java 21, exec-maven-plugin)
```

## Getting Started

The application requires **Java JDK 21+** and **Apache Maven 3.8.6+** (no external runtime dependencies beyond the standard JDK and Swing).

```bash
git clone https://github.com/mahmoud1126/Make_a_Square.git
cd Make_a_Square
git checkout develop
```

### Running the Application

Compile and launch the Swing GUI from the project root:

```bash
mvn compile exec:java
```

**GUI controls:**
- **Tetris Pieces spinners**: Select `4` or `5` standard tetrominoes (`I`, `O`, `T`, `L`, `J`, `S`, `Z`) totaling `16` cells and click **Solve Selected Pieces**.
- **Load File (`.txt`)**: Pick any puzzle file from the `samples/` directory via the dropdown menu (`sample1.txt` – `sample6.txt`).
- **Delay (ms) & Stop**: Adjust step delay (`0–1000 ms`) to control visualization speed, or click **Stop** to interrupt all running threads immediately.

### Custom `.txt` Puzzle Format

Drop custom polyomino files into `samples/` using the following layout (piece count `N`, followed by `rows cols` and the `0`/`1` shape matrix for each piece):

```text
4
2 3
111
101
2 4
0100
1111
1 2
11
2 3
001
111
```

## How the Multi-Threaded Solver Works

Rather than locking a shared board on every placement, `ThreadManager` separates UI responsiveness, thread coordination, and backtracking search across three layers:

1. **Coordinator & Rotation Partitioning**:
   Clicking **Solve** starts `Main-Solver-Thread` so the Swing UI never blocks. For an anchor piece, `Piece.getUniqueRotations()` computes its distinct `90°` orientations (`1` to `4`). The coordinator spawns `Worker-1 .. Worker-k`, fixing one unique rotation per worker (`Solver.solveWithFixedRotation()`), and awaits completion with `Thread.join()`.

2. **Lock-Free Search & Synchronized Merge**:
   Each `Worker-k` owns a private `Solver` instance and `int[4][4]` grid. On every placement or backtrack step, it emits a defensive board copy (`copyBoard()`) to its dedicated `BoardPanel` and sleeps for `delayMs`. Once a worker finishes exploring its assigned rotation, it acquires the monitor on `solutions` once to append newly discovered boards while filtering duplicates through `seenBoards`.
