import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;

public class XoxoGame extends JFrame {

    private static final int[][] WINS = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
        {0, 4, 8}, {2, 4, 6}
    };

    private static final Color BACKGROUND = new Color(17, 24, 39);
    private static final Color PANEL = new Color(31, 41, 55);
    private static final Color X_COLOR = new Color(56, 189, 248);
    private static final Color O_COLOR = new Color(251, 113, 133);
    private static final Color WIN_COLOR = new Color(22, 101, 52);

    private final JButton[] cells = new JButton[9];
    private final char[] board = new char[9];
    private final Random random = new Random();
    private final JLabel status = label("", 20);
    private final JLabel scoreLabel = label("", 16);
    private final JComboBox<String> mode =
            new JComboBox<>(new String[] {"2 Players", "Vs Computer"});
    private final Timer cpuTimer = new Timer(400, e -> cpuMove());

    private char turn;
    private boolean over;
    private int xWins, oWins, draws;

    public XoxoGame() {
        super("XOXO Game");
        cpuTimer.setRepeats(false);

        JPanel top = new JPanel(new GridLayout(4, 1, 0, 6));
        top.setOpaque(false);
        top.add(label("XOXO", 32));
        top.add(mode);
        top.add(scoreLabel);
        top.add(status);

        JPanel grid = new JPanel(new GridLayout(3, 3, 8, 8));
        grid.setOpaque(false);
        for (int i = 0; i < 9; i++) {
            final int index = i;
            JButton cell = button("");
            cell.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 56));
            cell.addActionListener(e -> {
                if (!isComputerTurn()) {
                    play(index);
                }
            });
            cells[i] = cell;
            grid.add(cell);
        }

        JButton newRound = button("New Round");
        newRound.addActionListener(e -> newRound());
        JButton reset = button("Reset Score");
        reset.addActionListener(e -> resetScore());

        JPanel bottom = new JPanel(new GridLayout(1, 2, 8, 0));
        bottom.setOpaque(false);
        bottom.add(newRound);
        bottom.add(reset);

        mode.addActionListener(e -> resetScore());

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.add(top, BorderLayout.NORTH);
        root.add(grid, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(380, 580);
        setMinimumSize(new Dimension(340, 500));
        setLocationRelativeTo(null);

        resetScore();
    }

    private static JLabel label(String text, int size) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        return label;
    }

    private static JButton button(String text) {
        JButton button = new JButton(text);
        button.setBackground(PANEL);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        return button;
    }

    private boolean vsComputer() {
        return mode.getSelectedIndex() == 1;
    }

    private boolean isComputerTurn() {
        return vsComputer() && turn == 'O';
    }

    private void newRound() {
        cpuTimer.stop();
        turn = 'X';
        over = false;
        for (int i = 0; i < 9; i++) {
            board[i] = ' ';
            cells[i].setText("");
            cells[i].setBackground(PANEL);
        }
        showTurn();
    }

    private void resetScore() {
        xWins = oWins = draws = 0;
        updateScore();
        newRound();
    }

    private void updateScore() {
        scoreLabel.setText("X: " + xWins + "     Draw: " + draws + "     O: " + oWins);
    }

    private void showTurn() {
        if (vsComputer()) {
            status.setText(turn == 'X' ? "Your turn (X)" : "Computer thinking...");
        } else {
            status.setText("Player " + turn + "'s turn");
        }
    }

    private int[] winningLine(char player) {
        for (int[] line : WINS) {
            if (board[line[0]] == player
                    && board[line[1]] == player
                    && board[line[2]] == player) {
                return line;
            }
        }
        return null;
    }

    private void play(int i) {
        if (over || board[i] != ' ') {
            return;
        }

        board[i] = turn;
        cells[i].setText(String.valueOf(turn));
        cells[i].setForeground(turn == 'X' ? X_COLOR : O_COLOR);

        int[] line = winningLine(turn);
        if (line != null) {
            for (int n : line) {
                cells[n].setBackground(WIN_COLOR);
            }
            if (turn == 'X') {
                xWins++;
            } else {
                oWins++;
            }
            String message = vsComputer()
                    ? (turn == 'X' ? "You win!" : "Computer wins!")
                    : "Player " + turn + " wins!";
            endRound(message);
            return;
        }

        if (new String(board).indexOf(' ') < 0) {
            draws++;
            endRound("It's a draw!");
            return;
        }

        turn = (turn == 'X') ? 'O' : 'X';
        showTurn();
        if (isComputerTurn()) {
            cpuTimer.start();
        }
    }

    private void endRound(String message) {
        over = true;
        updateScore();
        status.setText(message);
    }

    /** Returns a square that completes a line for the player, or -1. */
    private int finishingMove(char player) {
        for (int i = 0; i < 9; i++) {
            if (board[i] == ' ') {
                board[i] = player;
                boolean wins = winningLine(player) != null;
                board[i] = ' ';
                if (wins) {
                    return i;
                }
            }
        }
        return -1;
    }

    /** Win, else block, else centre, corner, side. Sometimes random. */
    private void cpuMove() {
        int move = finishingMove('O');
        if (move < 0) {
            move = finishingMove('X');
        }
        if (move < 0) {
            List<Integer> free = new ArrayList<>();
            List<Integer> corners = new ArrayList<>();
            for (int i = 0; i < 9; i++) {
                if (board[i] == ' ') {
                    free.add(i);
                    if (i == 0 || i == 2 || i == 6 || i == 8) {
                        corners.add(i);
                    }
                }
            }
            if (random.nextDouble() < 0.25) {
                move = free.get(random.nextInt(free.size()));
            } else if (board[4] == ' ') {
                move = 4;
            } else {
                List<Integer> choices = corners.isEmpty() ? free : corners;
                move = choices.get(random.nextInt(choices.size()));
            }
        }
        play(move);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Cross-platform look so button colours show on every OS
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Keep the default look
            }
            new XoxoGame().setVisible(true);
        });
    }
}