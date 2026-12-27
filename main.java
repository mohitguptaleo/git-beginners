import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;

class Main extends JFrame {
    private static final Color BACKGROUND = new Color(245, 247, 251);
    private static final Color NAVY = new Color(32, 48, 77);
    private static final Color BLUE = new Color(67, 105, 232);
    private static final Color GREEN = new Color(39, 174, 96);
    private static final Color RED = new Color(231, 76, 60);

    private final BoardPanel board = new BoardPanel();
    private final JLabel questionLabel = new JLabel("Press Start to play", SwingConstants.CENTER);
    private final JLabel timerLabel = new JLabel("01:00", SwingConstants.CENTER);
    private final JLabel scoreLabel = new JLabel("0 / 20", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel("Choose a time and press Start.", SwingConstants.CENTER);
    private final JComboBox<Integer> durationChoice = new JComboBox<Integer>(
            new Integer[] { 1, 2, 3 });
    private final JButton startButton = new JButton("Start Game");
    private final List<Problem> problems = createProblems();
    private final Timer clock;
    private Timer feedbackTimer;

    private int questionIndex;
    private int remainingSeconds = 60;
    private boolean running;
    private boolean showingFeedback;

    public Main() {
        super("Math Circle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 700));
        setSize(1160, 820);
        getContentPane().setBackground(BACKGROUND);

        clock = new Timer(1000, event -> tick());
        buildInterface();
        board.shuffleNumbers();
        setLocationRelativeTo(null);
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout(20, 18));
        root.setBackground(BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 24, 26));
        setContentPane(root);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Math Circle");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(NAVY);
        JLabel subtitle = new JLabel("Solve the problem, then find its answer on the circle.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(new Color(103, 115, 137));
        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitle);
        root.add(heading, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(22, 0));
        content.setOpaque(false);
        content.add(board, BorderLayout.CENTER);
        content.add(buildControls(), BorderLayout.EAST);
        root.add(content, BorderLayout.CENTER);
    }

    private JPanel buildControls() {
        JPanel controls = new JPanel();
        controls.setOpaque(false);
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setPreferredSize(new Dimension(285, 0));

        JPanel questionCard = card();
        questionCard.setLayout(new BoxLayout(questionCard, BoxLayout.Y_AXIS));
        JLabel questionHeading = headingLabel("CURRENT PROBLEM");
        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        questionLabel.setForeground(NAVY);
        questionLabel.setAlignmentX(CENTER_ALIGNMENT);
        questionCard.add(questionHeading);
        questionCard.add(Box.createVerticalStrut(18));
        questionCard.add(questionLabel);
        questionCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 142));

        JPanel timerCard = card();
        timerCard.setLayout(new BoxLayout(timerCard, BoxLayout.Y_AXIS));
        JLabel timerHeading = headingLabel("TIME LEFT");
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        timerLabel.setForeground(BLUE);
        timerLabel.setAlignmentX(CENTER_ALIGNMENT);
        timerCard.add(timerHeading);
        timerCard.add(Box.createVerticalStrut(10));
        timerCard.add(timerLabel);
        timerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JPanel scoreCard = card();
        scoreCard.setLayout(new BoxLayout(scoreCard, BoxLayout.Y_AXIS));
        JLabel scoreHeading = headingLabel("PROGRESS");
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 25));
        scoreLabel.setForeground(NAVY);
        scoreLabel.setAlignmentX(CENTER_ALIGNMENT);
        scoreCard.add(scoreHeading);
        scoreCard.add(Box.createVerticalStrut(8));
        scoreCard.add(scoreLabel);
        scoreCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));

        JLabel durationLabel = new JLabel("Game length (minutes)");
        durationLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        durationLabel.setForeground(NAVY);
        durationLabel.setAlignmentX(LEFT_ALIGNMENT);
        durationChoice.setFont(new Font("SansSerif", Font.PLAIN, 15));
        durationChoice.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        durationChoice.setAlignmentX(LEFT_ALIGNMENT);

        startButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        startButton.setForeground(Color.WHITE);
        startButton.setBackground(BLUE);
        startButton.setFocusPainted(false);
        startButton.setBorderPainted(false);
        startButton.setAlignmentX(LEFT_ALIGNMENT);
        startButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        startButton.addActionListener(event -> startGame());

        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statusLabel.setForeground(new Color(103, 115, 137));
        statusLabel.setAlignmentX(CENTER_ALIGNMENT);

        controls.add(questionCard);
        controls.add(Box.createVerticalStrut(14));
        controls.add(timerCard);
        controls.add(Box.createVerticalStrut(14));
        controls.add(scoreCard);
        controls.add(Box.createVerticalStrut(18));
        controls.add(durationLabel);
        controls.add(Box.createVerticalStrut(6));
        controls.add(durationChoice);
        controls.add(Box.createVerticalStrut(12));
        controls.add(startButton);
        controls.add(Box.createVerticalStrut(12));
        controls.add(statusLabel);
        return controls;
    }

    private JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 233, 241)),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        return panel;
    }

    private JLabel headingLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(new Color(133, 145, 165));
        label.setAlignmentX(CENTER_ALIGNMENT);
        return label;
    }

    private void startGame() {
        clock.stop();
        if (feedbackTimer != null) {
            feedbackTimer.stop();
            feedbackTimer = null;
        }
        int durationMinutes = (Integer) durationChoice.getSelectedItem();
        remainingSeconds = durationMinutes * 60;
        questionIndex = 0;
        running = true;
        showingFeedback = false;
        Collections.shuffle(problems);
        board.shuffleNumbers();
        board.clearFeedback();
        durationChoice.setEnabled(false);
        startButton.setText("Restart Game");
        scoreLabel.setText("0 / 20");
        statusLabel.setText("Select the correct answer on the circle.");
        updateTimerLabel();
        showCurrentProblem();
        clock.start();
    }

    private void tick() {
        remainingSeconds--;
        updateTimerLabel();
        if (remainingSeconds <= 0) {
            finishGame(false);
        }
    }

    private void updateTimerLabel() {
        timerLabel.setText(String.format("%02d:%02d",
                remainingSeconds / 60, remainingSeconds % 60));
        timerLabel.setForeground(remainingSeconds <= 10 ? RED : BLUE);
    }

    private void showCurrentProblem() {
        if (questionIndex < problems.size()) {
            questionLabel.setText(problems.get(questionIndex).expression + " = ?");
        }
    }

    private void selectNumber(int value) {
        if (!running || showingFeedback) {
            return;
        }

        showingFeedback = true;
        boolean correct = value == problems.get(questionIndex).answer;
        board.showFeedback(value, correct);

        feedbackTimer = new Timer(500, event -> {
            Timer completedTimer = (Timer) event.getSource();
            completedTimer.stop();
            if (feedbackTimer != completedTimer) {
                return;
            }
            feedbackTimer = null;
            if (!running) {
                return;
            }
            board.clearFeedback();
            showingFeedback = false;
            if (correct) {
                questionIndex++;
                scoreLabel.setText(questionIndex + " / 20");
                if (questionIndex == problems.size()) {
                    finishGame(true);
                } else {
                    statusLabel.setText("Correct! Keep going.");
                    showCurrentProblem();
                }
            } else {
                statusLabel.setText("Not quite. Try another number.");
            }
        });
        feedbackTimer.setRepeats(false);
        feedbackTimer.start();
    }

    private void finishGame(boolean completed) {
        clock.stop();
        if (feedbackTimer != null) {
            feedbackTimer.stop();
            feedbackTimer = null;
        }
        board.clearFeedback();
        running = false;
        showingFeedback = false;
        durationChoice.setEnabled(true);
        startButton.setText("Play Again");
        if (completed) {
            questionLabel.setText("All done!");
            statusLabel.setText("You solved all 20 problems!");
        } else {
            statusLabel.setText("Time's up! You solved " + questionIndex + " of 20.");
        }
    }

    private static List<Problem> createProblems() {
        List<Problem> list = new ArrayList<Problem>();
        list.add(new Problem("8 + 7", 15));
        list.add(new Problem("18 - 9", 9));
        list.add(new Problem("6 × 4", 24));
        list.add(new Problem("23 + 16", 39));
        list.add(new Problem("42 - 17", 25));
        list.add(new Problem("7 × 8", 56));
        list.add(new Problem("34 + 28", 62));
        list.add(new Problem("70 - 35", 35));
        list.add(new Problem("9 × 9", 81));
        list.add(new Problem("19 + 26", 45));
        list.add(new Problem("64 - 28", 36));
        list.add(new Problem("5 × 7", 35));
        list.add(new Problem("47 + 18", 65));
        list.add(new Problem("91 - 46", 45));
        list.add(new Problem("8 × 6", 48));
        list.add(new Problem("29 + 33", 62));
        list.add(new Problem("80 - 27", 53));
        list.add(new Problem("4 × 9", 36));
        list.add(new Problem("38 + 41", 79));
        list.add(new Problem("100 - 58", 42));
        return list;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception exception) {
                System.err.println("Could not apply the system look and feel: "
                        + exception.getMessage());
            }
            new Main().setVisible(true);
        });
    }

    private static final class Problem {
        private final String expression;
        private final int answer;

        private Problem(String expression, int answer) {
            this.expression = expression;
            this.answer = answer;
        }
    }

    private final class BoardPanel extends JPanel {
        private static final int[] ROW_COUNTS = { 6, 8, 10, 12, 14, 14, 12, 10, 8, 6 };
        private final List<Integer> numbers = new ArrayList<Integer>();
        private int feedbackValue = -1;
        private boolean feedbackCorrect;

        private BoardPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(680, 680));
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    int value = numberAt(event.getX(), event.getY());
                    if (value != -1) {
                        selectNumber(value);
                    }
                }
            });
        }

        private void shuffleNumbers() {
            numbers.clear();
            for (int number = 1; number <= 100; number++) {
                numbers.add(number);
            }
            Collections.shuffle(numbers);
            repaint();
        }

        private void showFeedback(int value, boolean correct) {
            feedbackValue = value;
            feedbackCorrect = correct;
            repaint();
        }

        private void clearFeedback() {
            feedbackValue = -1;
            repaint();
        }

        private int numberAt(int mouseX, int mouseY) {
            int diameter = Math.min(getWidth(), getHeight()) - 28;
            if (diameter <= 0) {
                return -1;
            }
            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;
            int tileWidth = Math.min(54, Math.max(34, (int) (diameter * 0.07)));
            int tileHeight = Math.min(36, Math.max(26, (int) (diameter * 0.047)));
            int numberIndex = 0;

            for (int row = 0; row < ROW_COUNTS.length; row++) {
                double yFraction = -0.9 + row * 0.2;
                int y = centerY + (int) (yFraction * diameter / 2.0);
                double halfChord = Math.sqrt(1.0 - yFraction * yFraction) * diameter / 2.0;
                int count = ROW_COUNTS[row];
                for (int column = 0; column < count; column++) {
                    int x = centerX + (int) (-halfChord
                            + (column + 0.5) * (2.0 * halfChord / count));
                    if (Math.abs(mouseX - x) <= tileWidth / 2
                            && Math.abs(mouseY - y) <= tileHeight / 2) {
                        return numbers.get(numberIndex);
                    }
                    numberIndex++;
                }
            }
            return -1;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (numbers.size() != 100) {
                return;
            }

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int diameter = Math.min(getWidth(), getHeight()) - 28;
            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;
            int left = centerX - diameter / 2;
            int top = centerY - diameter / 2;
            g.setPaint(new GradientPaint(left, top, Color.WHITE,
                    left + diameter, top + diameter, new Color(232, 239, 255)));
            g.fillOval(left, top, diameter, diameter);
            g.setColor(new Color(214, 223, 242));
            g.drawOval(left, top, diameter, diameter);

            int tileWidth = Math.min(54, Math.max(34, (int) (diameter * 0.07)));
            int tileHeight = Math.min(36, Math.max(26, (int) (diameter * 0.047)));
            g.setFont(new Font("SansSerif", Font.BOLD, Math.max(11, tileHeight / 2)));
            int numberIndex = 0;

            for (int row = 0; row < ROW_COUNTS.length; row++) {
                double yFraction = -0.9 + row * 0.2;
                int y = centerY + (int) (yFraction * diameter / 2.0);
                double halfChord = Math.sqrt(1.0 - yFraction * yFraction) * diameter / 2.0;
                int count = ROW_COUNTS[row];
                for (int column = 0; column < count; column++) {
                    int x = centerX + (int) (-halfChord
                            + (column + 0.5) * (2.0 * halfChord / count));
                    int value = numbers.get(numberIndex++);
                    boolean highlighted = value == feedbackValue;
                    Color fill = highlighted
                            ? (feedbackCorrect ? GREEN : RED)
                            : Color.WHITE;

                    g.setColor(fill);
                    g.fillRoundRect(x - tileWidth / 2, y - tileHeight / 2,
                            tileWidth, tileHeight, 10, 10);
                    g.setColor(highlighted ? fill : new Color(220, 226, 237));
                    g.drawRoundRect(x - tileWidth / 2, y - tileHeight / 2,
                            tileWidth, tileHeight, 10, 10);
                    g.setColor(highlighted ? Color.WHITE : NAVY);
                    String text = Integer.toString(value);
                    int textWidth = g.getFontMetrics().stringWidth(text);
                    int textY = y + (g.getFontMetrics().getAscent()
                            - g.getFontMetrics().getDescent()) / 2;
                    g.drawString(text, x - textWidth / 2, textY);
                }
            }
            g.dispose();
        }
    }
}