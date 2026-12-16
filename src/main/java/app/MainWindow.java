package app;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class MainWindow extends JFrame {

    private static final String SAMPLES_DIR = "samples";
    private static final String[] TETRIS_NAMES = {"I", "O", "T", "L", "J", "S", "Z"};
    private static final int[][][] TETRIS_SHAPES = {
            {{1, 1, 1, 1}},
            {{1, 1}, {1, 1}},
            {{1, 1, 1}, {0, 1, 0}},
            {{1, 0}, {1, 0}, {1, 1}},
            {{0, 1}, {0, 1}, {1, 1}},
            {{0, 1, 1}, {1, 1, 0}},
            {{1, 1, 0}, {0, 1, 1}}
    };

    private final JSpinner[] pieceSpinners = new JSpinner[TETRIS_NAMES.length];
    private final JSpinner delaySpinner = new JSpinner(new SpinnerNumberModel(100, 0, 1000, 20));
    private final JPanel boardsContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
    private final JTextArea outputArea = new JTextArea(12, 22);
    private final JLabel statusLabel = new JLabel("Choose 4 Tetris pieces (or load a .txt file) and click Solve.");

    private final List<BoardPanel> boardPanels = new ArrayList<>();
    private final ThreadManager threadManager;

    public MainWindow() {
        super("Make a Square (4x4) - Multi-Threaded Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        threadManager = new ThreadManager(100, new ThreadManager.ThreadListener() {
            @Override
            public void onThreadsStarted(int threadCount) {
                SwingUtilities.invokeLater(() -> createThreadBoards(threadCount));
            }

            @Override
            public void onBoardUpdated(int threadIndex, int[][] board) {
                SwingUtilities.invokeLater(() -> {
                    if (threadIndex >= 0 && threadIndex < boardPanels.size()) {
                        boardPanels.get(threadIndex).updateBoard(board);
                    }
                });
            }

            @Override
            public void onFinished(List<int[][]> solutions, String formattedResult) {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("Finished! Solutions found: " + solutions.size());
                    outputArea.setText(formattedResult);
                });
            }
        });

        add(buildTopControls(), BorderLayout.NORTH);
        add(new JScrollPane(boardsContainer), BorderLayout.CENTER);
        add(buildRightOutputPanel(), BorderLayout.EAST);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel buildTopControls() {
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));

        JPanel piecesRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        piecesRow.add(new JLabel("Tetris Pieces:"));
        for (int i = 0; i < TETRIS_NAMES.length; i++) {
            pieceSpinners[i] = new JSpinner(new SpinnerNumberModel(0, 0, 5, 1));
            piecesRow.add(new JLabel(TETRIS_NAMES[i] + ":"));
            piecesRow.add(pieceSpinners[i]);
        }

        JPanel actionsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        JButton solveBtn = new JButton("Solve Selected Pieces");
        JButton loadFileBtn = new JButton("Load File (.txt) \u25BE");
        JButton stopBtn = new JButton("Stop");

        solveBtn.addActionListener(e -> solveFromSpinners());
        loadFileBtn.addActionListener(e -> showFileList(loadFileBtn));
        stopBtn.addActionListener(e -> {
            threadManager.stop();
            statusLabel.setText("Stopped.");
        });

        actionsRow.add(new JLabel("Delay (ms):"));
        actionsRow.add(delaySpinner);
        actionsRow.add(solveBtn);
        actionsRow.add(loadFileBtn);
        actionsRow.add(stopBtn);

        topPanel.add(piecesRow);
        topPanel.add(actionsRow);
        return topPanel;
    }

    private JPanel buildRightOutputPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Solutions Output"));
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        rightPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        return rightPanel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        bar.add(statusLabel);
        return bar;
    }

    private void createThreadBoards(int threadCount) {
        boardsContainer.removeAll();
        boardPanels.clear();

        for (int i = 0; i < threadCount; i++) {
            BoardPanel panel = new BoardPanel("Thread " + (i + 1));
            boardPanels.add(panel);
            boardsContainer.add(panel);
        }

        boardsContainer.revalidate();
        boardsContainer.repaint();
    }

    private void solveFromSpinners() {
        List<Piece> pieces = new ArrayList<>();
        int id = 1;

        for (int i = 0; i < TETRIS_NAMES.length; i++) {
            int count = (Integer) pieceSpinners[i].getValue();
            for (int c = 0; c < count; c++) {
                pieces.add(new Piece(id++, TETRIS_SHAPES[i]));
            }
        }

        if (pieces.size() < 4 || pieces.size() > 5) {
            JOptionPane.showMessageDialog(this, "Please select 4 or 5 pieces (total 16 cells).");
            return;
        }

        startSolving(pieces, "Solving " + pieces.size() + " selected Tetris pieces...");
    }

    private void showFileList(JButton button) {
        File dir = new File(SAMPLES_DIR);
        File[] files = dir.listFiles(f -> f.isFile() && f.getName().toLowerCase().endsWith(".txt"));

        if (files == null || files.length == 0) {
            JOptionPane.showMessageDialog(this, "No .txt files found in directory: " + SAMPLES_DIR);
            return;
        }

        Arrays.sort(files, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));

        JPopupMenu popup = new JPopupMenu();
        for (File file : files) {
            JMenuItem item = new JMenuItem(file.getName());
            Dimension pref = item.getPreferredSize();
            item.setPreferredSize(new Dimension(Math.max(button.getWidth(), pref.width), pref.height));
            item.addActionListener(e -> solveFromFile(file));
            popup.add(item);
        }

        popup.show(button, 0, button.getHeight());
    }

    private void solveFromFile(File file) {
        try {
            List<Piece> pieces = readPiecesFromFile(file);
            startSolving(pieces, "Solving file: " + file.getName());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid file format: " + ex.getMessage());
        }
    }

    private List<Piece> readPiecesFromFile(File file) throws Exception {
        List<Piece> pieces = new ArrayList<>();
        try (Scanner sc = new Scanner(file)) {
            int numPieces = sc.nextInt();
            for (int id = 1; id <= numPieces; id++) {
                int rows = sc.nextInt();
                int cols = sc.nextInt();
                int[][] shape = new int[rows][cols];

                for (int r = 0; r < rows; r++) {
                    String token = sc.next();
                    if (token.length() == cols) {
                        for (int c = 0; c < cols; c++) {
                            shape[r][c] = token.charAt(c) - '0';
                        }
                    } else {
                        shape[r][0] = Integer.parseInt(token);
                        for (int c = 1; c < cols; c++) {
                            shape[r][c] = sc.nextInt();
                        }
                    }
                }
                pieces.add(new Piece(id, shape));
            }
        }
        return pieces;
    }

    private void startSolving(List<Piece> pieces, String statusText) {
        int delay = (Integer) delaySpinner.getValue();
        threadManager.setDelayMs(delay);
        outputArea.setText("");
        statusLabel.setText(statusText);
        threadManager.start(pieces);
    }
}
