import javax.swing.*;        // For JFrame, JPanel, JLabel, JMenu, JMenuItem, JMenuBar, JOptionPane, JTextArea, JScrollPane, Timer, SwingUtilities, UIManager, KeyStroke, Box
import java.awt.*;         // For BorderLayout, FlowLayout, Dimension, Color, Font, Graphics, Point
import java.io.*;
import java.awt.event.*;     // For KeyEvent, KeyAdapter, KeyListener
import java.util.List;       // For List<HighScore>
import java.util.Random;

public class SnakeGame extends JFrame {
    private GamePanel gamePanel;
    private javax.swing.Timer gameTimer, clockTimer;
    private int elapsedTime;
    private JLabel timerLabel, scoreLabel, levelLabel, pauseLabel;
    private JButton pauseButton;
    private Snake snake;
    private Food food;
    private Level currentLevel;
    private int currentLevelNumber, foodEaten;
    private boolean gameRunning, gameOver, gamePaused;

    private static final int GRID_SIZE = 20;
    private static final int GAME_WIDTH = 800;
    private static final int GAME_HEIGHT = 600;
    private static final int DELAY = 150;

    public SnakeGame() {
        setTitle("Snake Game - Use WASD to Move");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        initMenuBar();
        initComponents();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        startNewGame();
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");

        JMenuItem newGameItem = new JMenuItem("New Game");
        newGameItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, KeyEvent.CTRL_DOWN_MASK));
        newGameItem.addActionListener(e -> startNewGame());
        gameMenu.add(newGameItem);

        JMenuItem pauseItem = new JMenuItem("Pause/Resume");
        pauseItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, KeyEvent.CTRL_DOWN_MASK));
        pauseItem.addActionListener(e -> togglePause());
        gameMenu.add(pauseItem);

        JMenuItem highScoresItem = new JMenuItem("High Scores");
        highScoresItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, KeyEvent.CTRL_DOWN_MASK));
        highScoresItem.addActionListener(e -> showHighScores());
        gameMenu.add(highScoresItem);

        gameMenu.addSeparator();
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        gameMenu.add(exitItem);

        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        infoPanel.setBackground(new Color(34, 34, 34));

        timerLabel = new JLabel("Time: 0s");
        timerLabel.setForeground(Color.WHITE);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 16));

        scoreLabel = new JLabel("Food: 0");
        scoreLabel.setForeground(Color.YELLOW);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));

        levelLabel = new JLabel("Level: 1");
        levelLabel.setForeground(Color.CYAN);
        levelLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel controlsLabel = new JLabel("Controls: W/A/S/D");
        controlsLabel.setForeground(Color.LIGHT_GRAY);
        controlsLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        // MOUSE HANDLER: Pause button
        pauseButton = new JButton("⏸ Pause");
        pauseButton.setFont(new Font("Arial", Font.BOLD, 14));
        pauseButton.setFocusable(false);
        pauseButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                togglePause();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                pauseButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
        });

        pauseLabel = new JLabel("");
        pauseLabel.setForeground(Color.ORANGE);
        pauseLabel.setFont(new Font("Arial", Font.BOLD, 16));

        infoPanel.add(timerLabel);
        infoPanel.add(scoreLabel);
        infoPanel.add(levelLabel);
        infoPanel.add(pauseButton);
        infoPanel.add(pauseLabel);
        infoPanel.add(Box.createHorizontalStrut(30));
        infoPanel.add(controlsLabel);

        mainPanel.add(infoPanel, BorderLayout.NORTH);
        gamePanel = new GamePanel();
        mainPanel.add(gamePanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void togglePause() {
        if (gameOver) return;

        gamePaused = !gamePaused;
        if (gamePaused) {
            pauseButton.setText("▶ Resume");
            pauseLabel.setText("PAUSED");
        } else {
            pauseButton.setText("⏸ Pause");
            pauseLabel.setText("");
            gamePanel.requestFocusInWindow();
        }
        gamePanel.repaint();
    }

    private void startNewGame() {
        gameRunning = false;
        gameOver = false;
        gamePaused = false;
        foodEaten = 0;
        elapsedTime = 0;
        currentLevelNumber = 1;

        if (gameTimer != null) gameTimer.stop();
        if (clockTimer != null) clockTimer.stop();

        pauseButton.setText("⏸ Pause");
        pauseLabel.setText("");

        loadLevel(currentLevelNumber);
        initializeGame();
        gameRunning = true;

        gameTimer = new javax.swing.Timer(DELAY, e -> gameLoop());
        gameTimer.start();
        clockTimer = new javax.swing.Timer(1000, e -> updateTimer());
        clockTimer.start();
        gamePanel.requestFocusInWindow();
    }

    private void loadLevel(int levelNum) {
        try {
            currentLevel = Level.loadFromFile("level" + levelNum + ".txt");
            levelLabel.setText("Level: " + levelNum);
        } catch (IOException e) {
            currentLevel = Level.generateLevel(levelNum);
            levelLabel.setText("Level: " + levelNum );
        }
    }

    private void initializeGame() {
        int gridWidth = GAME_WIDTH / GRID_SIZE;
        int gridHeight = GAME_HEIGHT / GRID_SIZE;
        snake = new Snake(gridWidth / 2, gridHeight / 2);
        spawnFood();
        scoreLabel.setText("Food: " + foodEaten);
        timerLabel.setText("Time: 0s");
    }

    private void spawnFood() {
        int gridWidth = GAME_WIDTH / GRID_SIZE;
        int gridHeight = GAME_HEIGHT / GRID_SIZE;
        Random rand = new Random();
        int attempts = 0;

        while (attempts < 1000) {
            int x = rand.nextInt(gridWidth);
            int y = rand.nextInt(gridHeight);
            if (!snake.occupies(x, y) && !currentLevel.hasRock(x, y)) {
                food = new Food(x, y);
                return;
            }
            attempts++;
        }
        endGame();
    }

    private void gameLoop() {
        if (!gameRunning || gameOver || gamePaused) return;

        snake.move();
        Point head = snake.getHead();

        if (head.x < 0 || head.x >= GAME_WIDTH / GRID_SIZE ||
                head.y < 0 || head.y >= GAME_HEIGHT / GRID_SIZE) {
            endGame();
            return;
        }

        if (snake.checkSelfCollision()) {
            endGame();
            return;
        }

        if (currentLevel.hasRock(head.x, head.y)) {
            endGame();
            return;
        }

        if (head.x == food.getX() && head.y == food.getY()) {
            snake.grow();
            foodEaten++;
            scoreLabel.setText("Food: " + foodEaten);
            spawnFood();

            if (foodEaten % 10 == 0 && foodEaten > 0) {
                currentLevelNumber++;
                if (currentLevelNumber <= 10) {
                    loadLevel(currentLevelNumber);
                } else {
                    currentLevelNumber = 10;
                }
            }
        }

        gamePanel.repaint();
    }

    private void updateTimer() {
        if (gameRunning && !gameOver && !gamePaused) {
            elapsedTime++;
            int minutes = elapsedTime / 60;
            int seconds = elapsedTime % 60;
            timerLabel.setText(String.format("Time: %d:%02d", minutes, seconds));
        }
    }

    private void endGame() {
        gameRunning = false;
        gameOver = true;
        gameTimer.stop();
        clockTimer.stop();

        String message = String.format(
                "Game Over!\n\nYou ate %d food pieces.\nTime: %d seconds\n\nEnter your name:",
                foodEaten, elapsedTime
        );

        String name = JOptionPane.showInputDialog(this, message,
                "Game Over", JOptionPane.PLAIN_MESSAGE);

        if (name != null && !name.trim().isEmpty()) {
            DatabaseHighScoreManager.addScore(name.trim(), foodEaten, elapsedTime);
            JOptionPane.showMessageDialog(this,
                    "Score saved!\nCheck the High Scores to see your ranking.",
                    "Score Saved", JOptionPane.INFORMATION_MESSAGE);
        }

        int option = JOptionPane.showConfirmDialog(this,
                "Play again?", "Game Over", JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            startNewGame();
        }
    }

    private void showHighScores() {
        List<HighScore> scores = DatabaseHighScoreManager.getTopScores(10);
        StringBuilder sb = new StringBuilder();
        sb.append("╔════╦══════════════════════╦══════════╦═══════════╗\n");
        sb.append(String.format("║ %-2s ║ %-20s ║ %-8s ║ %-9s ║\n",
                "Rank", "Name", "Food", "Time"));
        sb.append("╠════╬══════════════════════╬══════════╬═══════════╣\n");

        if (scores.isEmpty()) {
            sb.append("║    No high scores yet. Play and set a record!    ║\n");
        } else {
            for (int i = 0; i < scores.size(); i++) {
                HighScore score = scores.get(i);
                int minutes = score.getTime() / 60;
                int seconds = score.getTime() % 60;
                sb.append(String.format("║ %-2d ║ %-20s ║ %-8d ║ %2d:%02d     ║\n",
                        i + 1,
                        score.getName().length() > 20 ?
                                score.getName().substring(0, 17) + "..." : score.getName(),
                        score.getScore(),
                        minutes, seconds));
            }
        }

        sb.append("╚════╩══════════════════════╩══════════╩═══════════╝");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(new Color(245, 245, 245));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 300));
        JOptionPane.showMessageDialog(this, scrollPane,
                "High Scores - Top 10", JOptionPane.PLAIN_MESSAGE);
    }

    private class GamePanel extends JPanel {
        public GamePanel() {
            setPreferredSize(new Dimension(GAME_WIDTH, GAME_HEIGHT));
            setBackground(new Color(20, 20, 20));
            setFocusable(true);

            // KEYBOARD HANDLER
            addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    if (!gameRunning || gameOver) return;

                    // P key for pause
                    if (e.getKeyCode() == KeyEvent.VK_P) {
                        togglePause();
                        return;
                    }

                    if (gamePaused) return;

                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_W:
                        case KeyEvent.VK_UP:
                            snake.setDirection(Direction.UP);
                            break;
                        case KeyEvent.VK_S:
                        case KeyEvent.VK_DOWN:
                            snake.setDirection(Direction.DOWN);
                            break;
                        case KeyEvent.VK_A:
                        case KeyEvent.VK_LEFT:
                            snake.setDirection(Direction.LEFT);
                            break;
                        case KeyEvent.VK_D:
                        case KeyEvent.VK_RIGHT:
                            snake.setDirection(Direction.RIGHT);
                            break;
                    }
                }
            });

            // MOUSE HANDLER: Click game panel to pause/resume
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (!gameOver && gameRunning) {
                        togglePause();
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    setCursor(new Cursor(Cursor.HAND_CURSOR));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                }
            });
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (currentLevel != null) currentLevel.draw(g, GRID_SIZE);
            if (food != null) food.draw(g, GRID_SIZE);
            if (snake != null) snake.draw(g, GRID_SIZE);

            // Draw grid
            g.setColor(new Color(30, 30, 30));
            for (int i = 0; i < GAME_WIDTH; i += GRID_SIZE) {
                g.drawLine(i, 0, i, GAME_HEIGHT);
            }
            for (int i = 0; i < GAME_HEIGHT; i += GRID_SIZE) {
                g.drawLine(0, i, GAME_WIDTH, i);
            }

            // Draw pause overlay
            if (gamePaused) {
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(0, 0, GAME_WIDTH, GAME_HEIGHT);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 48));
                String pauseText = "PAUSED";
                FontMetrics fm = g.getFontMetrics();
                int textWidth = fm.stringWidth(pauseText);
                g.drawString(pauseText, (GAME_WIDTH - textWidth) / 2, GAME_HEIGHT / 2);

                g.setFont(new Font("Arial", Font.PLAIN, 20));
                String instruction = "Click or press P to resume";
                textWidth = g.getFontMetrics().stringWidth(instruction);
                g.drawString(instruction, (GAME_WIDTH - textWidth) / 2, GAME_HEIGHT / 2 + 50);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new SnakeGame();
        });
    }
}
