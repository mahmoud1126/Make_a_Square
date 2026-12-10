package app;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Piece {

    private final int id;
    private final int rows;
    private final int cols;
    private final int[][] shape;
    private final int solidCellCount;

    public Piece(int id, int[][] shape) {
        this.id = id;
        this.rows = shape.length;
        this.cols = shape[0].length;
        this.shape = new int[rows][cols];

        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                this.shape[r][c] = shape[r][c];
                if (shape[r][c] == 1) {
                    count++;
                }
            }
        }
        this.solidCellCount = count;
    }

    public int getId() {
        return id;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int[][] getShape() {
        return shape;
    }

    public int getSolidCellCount() {
        return solidCellCount;
    }


    public Piece rotate90() {
        int[][] rotated = new int[cols][rows];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                rotated[c][rows - 1 - r] = shape[r][c];
            }
        }
        return new Piece(id, rotated);
    }


    public List<Piece> getUniqueRotations() {
        List<Piece> unique = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        Piece current = this;
        for (int i = 0; i < 4; i++) {
            String key = current.shapeKey();
            if (seen.add(key)) {
                unique.add(current);
            }
            current = current.rotate90();
        }
        return unique;
    }

    private String shapeKey() {
        StringBuilder sb = new StringBuilder();
        sb.append(rows).append('x').append(cols).append(':');
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                sb.append(shape[r][c]);
            }
            sb.append('/');
        }
        return sb.toString();
    }
}
