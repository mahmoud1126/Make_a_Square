package app;

import java.util.ArrayList;
import java.util.List;

public class Solver {

    public static final int BOARD_SIZE = 4;

    
    public interface StepListener {
        void onBoardUpdated(int[][] boardSnapshot);
    }

    private final int[][] board;
    private final List<int[][]> solutions;
    private StepListener stepListener;
    private long delayMs;
    private boolean stopOnFirstSolution;

    public Solver() {
        this(null, 0, false);
    }

    public Solver(StepListener stepListener, long delayMs, boolean stopOnFirstSolution) {
        this.board = new int[BOARD_SIZE][BOARD_SIZE];
        this.solutions = new ArrayList<>();
        this.stepListener = stepListener;
        this.delayMs = Math.max(0, delayMs);
        this.stopOnFirstSolution = stopOnFirstSolution;
    }


    public boolean canPlace(Piece piece, int startRow, int startCol) {
        if (startRow < 0 || startCol < 0 || startRow + piece.getRows() > BOARD_SIZE || startCol + piece.getCols() > BOARD_SIZE) {
            return false;
        }

        int[][] shape = piece.getShape();
        for (int r = 0; r < piece.getRows(); r++) {
            for (int c = 0; c < piece.getCols(); c++) {
                if (shape[r][c] == 1 && board[startRow + r][startCol + c] != 0) {
                    return false; 
                }
            }
        }
        return true;
    }

    private void place(Piece piece, int startRow, int startCol) {
        int[][] shape = piece.getShape();
        int id = piece.getId();
        for (int r = 0; r < piece.getRows(); r++) {
            for (int c = 0; c < piece.getCols(); c++) {
                if (shape[r][c] == 1) {
                    board[startRow + r][startCol + c] = id;
                }
            }
        }
    }

    private void remove(Piece piece, int startRow, int startCol) {
        int[][] shape = piece.getShape();
        for (int r = 0; r < piece.getRows(); r++) {
            for (int c = 0; c < piece.getCols(); c++) {
                if (shape[r][c] == 1) {
                    board[startRow + r][startCol + c] = 0;
                }
            }
        }
    }

    public int[][] copyBoard() {
        int[][] copy = new int[BOARD_SIZE][BOARD_SIZE];
        for (int r = 0; r < BOARD_SIZE; r++) {
            System.arraycopy(board[r], 0, copy[r], 0, BOARD_SIZE);
        }
        return copy;
    }

    private void clearBoard() {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                board[r][c] = 0;
            }
        }
    }

    private void notifyStep() {
        if (stepListener != null) {
            stepListener.onBoardUpdated(copyBoard());
        }
        if (delayMs > 0) {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }


    public List<int[][]> solveWithFixedRotation(Piece fixedRotatedPiece, List<Piece> remainingPieces) {
        clearBoard();
        solutions.clear();

        if (fixedRotatedPiece == null || remainingPieces == null) {
            return solutions;
        }

        int totalCells = fixedRotatedPiece.getSolidCellCount();
        for (Piece p : remainingPieces) {
            totalCells += p.getSolidCellCount();
        }
        if (totalCells != BOARD_SIZE * BOARD_SIZE) {
            return solutions;
        }

        int maxRow = BOARD_SIZE - fixedRotatedPiece.getRows();
        int maxCol = BOARD_SIZE - fixedRotatedPiece.getCols();

        for (int r = 0; r <= maxRow; r++) {
            for (int c = 0; c <= maxCol; c++) {
                if (Thread.currentThread().isInterrupted()) {
                    return solutions;
                }
                if (canPlace(fixedRotatedPiece, r, c)) {
                    place(fixedRotatedPiece, r, c);
                    notifyStep();

                    backtrack(remainingPieces, 0);

                    if (stopOnFirstSolution && !solutions.isEmpty()) {
                        return solutions;
                    }

                    remove(fixedRotatedPiece, r, c);
                    notifyStep();
                }
            }
        }
        return solutions;
    }


    private void backtrack(List<Piece> pieces, int index) {
        if (Thread.currentThread().isInterrupted()) {
            return;
        }


        if (index == pieces.size()) {
            solutions.add(copyBoard());
            return;
        }

        Piece currentPiece = pieces.get(index);
        for (Piece rotated : currentPiece.getUniqueRotations()) {
            int maxRow = BOARD_SIZE - rotated.getRows();
            int maxCol = BOARD_SIZE - rotated.getCols();

            for (int r = 0; r <= maxRow; r++) {
                for (int c = 0; c <= maxCol; c++) {
                    if (Thread.currentThread().isInterrupted()) {
                        return;
                    }
                    if (canPlace(rotated, r, c)) {
                        place(rotated, r, c);
                        notifyStep();

                        backtrack(pieces, index + 1);

                        if (stopOnFirstSolution && !solutions.isEmpty()) {
                            return;
                        }

                        remove(rotated, r, c);
                        notifyStep();
                    }
                }
            }
        }
    }


    public List<int[][]> solveAll(List<Piece> allPieces) {
        List<int[][]> allSolutions = new ArrayList<>();
        if (allPieces == null || allPieces.isEmpty()) {
            return allSolutions;
        }

        Piece first = allPieces.get(0);
        List<Piece> rest = allPieces.subList(1, allPieces.size());

        for (Piece rotation : first.getUniqueRotations()) {
            allSolutions.addAll(solveWithFixedRotation(rotation, rest));
            if (stopOnFirstSolution && !allSolutions.isEmpty()) {
                break;
            }
        }
        return allSolutions;
    }


    public static String formatBoard(int[][] grid) {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                sb.append(grid[r][c]);
            }
            if (r < BOARD_SIZE - 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }


    public static String formatSolutions(List<int[][]> foundSolutions) {
        if (foundSolutions == null || foundSolutions.isEmpty()) {
            return "No solution possible";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < foundSolutions.size(); i++) {
            sb.append(formatBoard(foundSolutions.get(i)));
            if (i < foundSolutions.size() - 1) {
                sb.append("\n\n");
            }
        }
        return sb.toString();
    }

    public List<int[][]> getSolutions() {
        return solutions;
    }

    public void setStepListener(StepListener stepListener) {
        this.stepListener = stepListener;
    }

    public void setDelayMs(long delayMs) {
        this.delayMs = Math.max(0, delayMs);
    }

    public void setStopOnFirstSolution(boolean stopOnFirstSolution) {
        this.stopOnFirstSolution = stopOnFirstSolution;
    }
}