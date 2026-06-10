import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class NumberGuessingGame extends JFrame {

    private int secretNumber;
    private int attempts;
    private final int MIN = 1;
    private final int MAX = 100;

    private JTextField guessField;
    private JLabel feedbackLabel;
    private JLabel attemptsLabel;
    private JLabel rangeHintLabel;
    private JButton guessButton;
    private JButton newGameButton;
    private JProgressBar progressBar;

    public NumberGuessingGame() {
        setTitle("Number Guessing Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        initUI();
        startNewGame();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initUI() {
        // ── Main panel ──────────────────────────────────────────────────
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(new EmptyBorder(24, 32, 24, 32));
        main.setBackground(Color.WHITE);

        // Title
        JLabel title = new JLabel("Number Guessing Game");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setForeground(new Color(30, 30, 30));

        JLabel subtitle = new JLabel("Guess a number between " + MIN + " and " + MAX);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Guess input row ──────────────────────────────────────────────
        guessField = new JTextField(8);
        guessField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        guessField.setHorizontalAlignment(JTextField.CENTER);
        guessField.setMaximumSize(new Dimension(120, 42));
        guessField.addActionListener(e -> handleGuess());

        guessButton = new JButton("Guess");
        styleButton(guessButton, new Color(59, 130, 246), Color.WHITE);
        guessButton.addActionListener(e -> handleGuess());

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        inputRow.setBackground(Color.WHITE);
        inputRow.add(guessField);
        inputRow.add(guessButton);

        // ── Feedback label ───────────────────────────────────────────────
        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        feedbackLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Range hint (e.g. "Try between 50 and 100")
        rangeHintLabel = new JLabel(" ");
        rangeHintLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        rangeHintLabel.setForeground(new Color(120, 120, 120));
        rangeHintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        rangeHintLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // ── Attempts counter ─────────────────────────────────────────────
        attemptsLabel = new JLabel("Attempts: 0");
        attemptsLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        attemptsLabel.setForeground(new Color(100, 100, 100));
        attemptsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Progress bar (visual difficulty hint) ───────────────────────
        progressBar = new JProgressBar(0, 10);
        progressBar.setMaximumSize(new Dimension(300, 8));
        progressBar.setStringPainted(false);
        progressBar.setForeground(new Color(59, 130, 246));
        progressBar.setBackground(new Color(230, 230, 230));

        // ── New game button ───────────────────────────────────────────────
        newGameButton = new JButton("New Game");
        styleButton(newGameButton, new Color(240, 240, 240), new Color(60, 60, 60));
        newGameButton.addActionListener(e -> startNewGame());
        newGameButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Assemble ─────────────────────────────────────────────────────
        main.add(title);
        main.add(Box.createVerticalStrut(4));
        main.add(subtitle);
        main.add(Box.createVerticalStrut(20));
        main.add(inputRow);
        main.add(Box.createVerticalStrut(18));
        main.add(feedbackLabel);
        main.add(Box.createVerticalStrut(4));
        main.add(rangeHintLabel);
        main.add(Box.createVerticalStrut(16));
        main.add(attemptsLabel);
        main.add(Box.createVerticalStrut(10));
        main.add(progressBar);
        main.add(Box.createVerticalStrut(20));
        main.add(newGameButton);

        setContentPane(main);
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
            new LineBorder(bg.darker(), 1, true),
            new EmptyBorder(8, 20, 8, 20)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void startNewGame() {
        secretNumber = new Random().nextInt(MAX - MIN + 1) + MIN;
        attempts = 0;
        guessField.setText("");
        guessField.setEnabled(true);
        guessButton.setEnabled(true);
        feedbackLabel.setText("Enter your first guess!");
        feedbackLabel.setForeground(new Color(60, 60, 60));
        rangeHintLabel.setText(" ");
        attemptsLabel.setText("Attempts: 0");
        progressBar.setValue(0);
        guessField.requestFocusInWindow();
    }

    private void handleGuess() {
        String input = guessField.getText().trim();
        int guess;

        try {
            guess = Integer.parseInt(input);
        } catch (NumberFormatException ex) {
            feedbackLabel.setText("Please enter a valid number.");
            feedbackLabel.setForeground(new Color(220, 38, 38));
            rangeHintLabel.setText(" ");
            guessField.selectAll();
            return;
        }

        if (guess < MIN || guess > MAX) {
            feedbackLabel.setText("Out of range! Enter a number between " + MIN + " and " + MAX + ".");
            feedbackLabel.setForeground(new Color(220, 38, 38));
            rangeHintLabel.setText(" ");
            guessField.selectAll();
            return;
        }

        attempts++;
        attemptsLabel.setText("Attempts: " + attempts);
        progressBar.setValue(Math.min(attempts, 10));
        guessField.selectAll();

        if (guess == secretNumber) {
            // ── Win ──
            String msg = attempts == 1
                ? "🎉 Incredible! First try!"
                : "🎉 Correct! You got it in " + attempts + " attempt" + (attempts == 1 ? "" : "s") + "!";
            feedbackLabel.setText(msg);
            feedbackLabel.setForeground(new Color(22, 163, 74));
            rangeHintLabel.setText("The number was " + secretNumber + ". Press 'New Game' to play again.");
            guessField.setEnabled(false);
            guessButton.setEnabled(false);
            progressBar.setForeground(new Color(22, 163, 74));

        } else if (guess < secretNumber) {
            feedbackLabel.setText("Too low! ↑ Go higher.");
            feedbackLabel.setForeground(new Color(37, 99, 235));
            rangeHintLabel.setText("Try between " + (guess + 1) + " and " + MAX);

        } else {
            feedbackLabel.setText("Too high! ↓ Go lower.");
            feedbackLabel.setForeground(new Color(220, 38, 38));
            rangeHintLabel.setText("Try between " + MIN + " and " + (guess - 1));
        }
    }

    public static void main(String[] args) {
        // Run on the Event Dispatch Thread
        SwingUtilities.invokeLater(NumberGuessingGame::new);
    }
}
