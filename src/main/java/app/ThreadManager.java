package app;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ThreadManager {


    public interface ThreadListener {
        void onThreadsStarted(int threadCount);
        void onBoardUpdated(int threadIndex, int[][] board);
        void onFinished(List<int[][]> solutions, String formattedResult);
    }

    private final List<int[][]> solutions = new ArrayList<>();
    private final Set<String> seenBoards = new HashSet<>();
    private final List<Thread> workerThreads = new ArrayList<>();

    private Thread coordinatorThread;
    private volatile boolean stopped = false;
    private long delayMs;
    private ThreadListener listener;

    public ThreadManager(long delayMs, ThreadListener listener) {
        this.delayMs = delayMs;
        this.listener = listener;
    }


    public void start(List<Piece> pieces) {
        stop();
        stopped = false;

        synchronized (solutions) {
            solutions.clear();
            seenBoards.clear();
        }

        coordinatorThread = new Thread(() -> runCoordinator(pieces), "Main-Solver-Thread");
        coordinatorThread.start();
    }


    private void runCoordinator(List<Piece> pieces) {
        if (pieces != null && !pieces.isEmpty()) {
            for (int i = 0; i < pieces.size() && !stopped; i++) {
                Piece selectedPiece = pieces.get(i);
                List<Piece> remainingPieces = getRemainingPieces(pieces, i);
                List<Piece> rotations = selectedPiece.getUniqueRotations();

                if (listener != null) {
                    listener.onThreadsStarted(rotations.size());
                }

                workerThreads.clear();


                for (int t = 0; t < rotations.size(); t++) {
                    final int threadIndex = t;
                    final Piece rotatedPiece = rotations.get(t);

                    Thread worker = new Thread(
                            () -> runWorker(threadIndex, rotatedPiece, remainingPieces),
                            "Worker-" + (t + 1)
                    );
                    workerThreads.add(worker);
                    worker.start();
                }


                for (Thread worker : workerThreads) {
                    try {
                        worker.join();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }


                synchronized (solutions) {
                    if (!solutions.isEmpty()) {
                        break;
                    }
                }
            }
        }


        if (listener != null && !stopped) {
            List<int[][]> resultCopy;
            synchronized (solutions) {
                resultCopy = new ArrayList<>(solutions);
            }
            listener.onFinished(resultCopy, Solver.formatSolutions(resultCopy));
        }
    }


    private void runWorker(int threadIndex, Piece fixedRotation, List<Piece> remainingPieces) {
        Solver solver = new Solver(boardSnapshot -> {
            if (stopped) {
                Thread.currentThread().interrupt();
                return;
            }
            if (listener != null) {
                listener.onBoardUpdated(threadIndex, boardSnapshot);
            }
        }, delayMs, false);

        List<int[][]> found = solver.solveWithFixedRotation(fixedRotation, remainingPieces);


        synchronized (solutions) {
            for (int[][] board : found) {
                String key = Solver.formatBoard(board);
                if (seenBoards.add(key)) {
                    solutions.add(board);
                }
            }
        }
    }


    public void stop() {
        stopped = true;
        for (Thread worker : new ArrayList<>(workerThreads)) {
            if (worker != null) {
                worker.interrupt();
            }
        }
        if (coordinatorThread != null && coordinatorThread != Thread.currentThread()) {
            coordinatorThread.interrupt();
            try {
                coordinatorThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private List<Piece> getRemainingPieces(List<Piece> pieces, int skipIndex) {
        List<Piece> rest = new ArrayList<>();
        for (int i = 0; i < pieces.size(); i++) {
            if (i != skipIndex) {
                rest.add(pieces.get(i));
            }
        }
        return rest;
    }

    public List<int[][]> getSolutions() {
        synchronized (solutions) {
            return new ArrayList<>(solutions);
        }
    }

    public void setDelayMs(long delayMs) {
        this.delayMs = delayMs;
    }
}
