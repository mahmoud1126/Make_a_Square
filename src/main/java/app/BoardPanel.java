package app;

import javax.swing.*;
import java.awt.*;

public class BoardPanel extends JPanel {

    private static final Color EMPTY_COLOR = new Color(240, 240, 240);
    private static final Color[] PIECE_COLORS = {
            new Color(66, 135, 245),   
            new Color(76, 175, 80),    
            new Color(255, 152, 0),    
            new Color(156, 39, 176),   
            new Color(229, 57, 53)     
    };

    private final JLabel[][] cells = new JLabel[Solver.BOARD_SIZE][Solver.BOARD_SIZE];

    public BoardPanel(String title) {
        setLayout(new GridLayout(Solver.BOARD_SIZE, Solver.BOARD_SIZE, 3, 3));
        setBorder(BorderFactory.createTitledBorder(title));
        setPreferredSize(new Dimension(180, 180));
        setBackground(Color.DARK_GRAY);

        Font cellFont = new Font("SansSerif", Font.BOLD, 18);

        for (int r = 0; r < Solver.BOARD_SIZE; r++) {
            for (int c = 0; c < Solver.BOARD_SIZE; c++) {
                JLabel cell = new JLabel("", SwingConstants.CENTER);
                cell.setOpaque(true);
                cell.setBackground(EMPTY_COLOR);
                cell.setFont(cellFont);
                cells[r][c] = cell;
                add(cell);
            }
        }
    }

    public void updateBoard(int[][] board) {
        if (board == null) {
            return;
        }
        for (int r = 0; r < Solver.BOARD_SIZE; r++) {
            for (int c = 0; c < Solver.BOARD_SIZE; c++) {
                int id = board[r][c];
                if (id <= 0) {
                    cells[r][c].setText("");
                    cells[r][c].setBackground(EMPTY_COLOR);
                } else {
                    cells[r][c].setText(String.valueOf(id));
                    cells[r][c].setForeground(Color.WHITE);
                    cells[r][c].setBackground(PIECE_COLORS[(id - 1) % PIECE_COLORS.length]);
                }
            }
        }
    }
}
