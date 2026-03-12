import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class GamePanel extends JPanel implements ActionListener, KeyListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int UNIT_SIZE = 25;
    private static final int GAME_UNITS = (WIDTH * HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    private static final int DELAY = 75;

    private int[] snakeX = new int[GAME_UNITS];
    private int[] snakeY = new int[GAME_UNITS];
    private int snakeLength = 3;
    
    private int foodX;
    private int foodY;
    
    private char direction = 'R';
    private char nextDirection = 'R';
    private boolean gameOver = false;
    private int score = 0;
    
    private javax.swing.Timer gameTimer;
    private Random random;

    public GamePanel() {
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(new Color(30, 30, 30));
        this.setFocusable(true);
        this.addKeyListener(this);
        
        random = new Random();
        snakeX[0] = WIDTH / 2;
        snakeY[0] = HEIGHT / 2;
        snakeX[1] = snakeX[0] - UNIT_SIZE;
        snakeY[1] = snakeY[0];
        snakeX[2] = snakeX[1] - UNIT_SIZE;
        snakeY[2] = snakeY[0];
        
        generateFood();
        
        gameTimer = new javax.swing.Timer(DELAY, this);
        gameTimer.start();
    }

    private void generateFood() {
        foodX = random.nextInt((WIDTH / UNIT_SIZE)) * UNIT_SIZE;
        foodY = random.nextInt((HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            updateDirection();
            moveSnake();
            checkCollisions();
            checkFoodCollision();
        }
        repaint();
    }

    private void updateDirection() {
        direction = nextDirection;
    }

    private void moveSnake() {
        for (int i = snakeLength; i > 0; i--) {
            snakeX[i] = snakeX[i - 1];
            snakeY[i] = snakeY[i - 1];
        }

        switch (direction) {
            case 'U':
                snakeY[0] -= UNIT_SIZE;
                break;
            case 'D':
                snakeY[0] += UNIT_SIZE;
                break;
            case 'L':
                snakeX[0] -= UNIT_SIZE;
                break;
            case 'R':
                snakeX[0] += UNIT_SIZE;
                break;
        }

        // Wrap around edges
        if (snakeX[0] < 0) {
            snakeX[0] = WIDTH - UNIT_SIZE;
        }
        if (snakeX[0] >= WIDTH) {
            snakeX[0] = 0;
        }
        if (snakeY[0] < 0) {
            snakeY[0] = HEIGHT - UNIT_SIZE;
        }
        if (snakeY[0] >= HEIGHT) {
            snakeY[0] = 0;
        }
    }

    private void checkCollisions() {
        // Check if head hits the body
        for (int i = 1; i < snakeLength; i++) {
            if (snakeX[0] == snakeX[i] && snakeY[0] == snakeY[i]) {
                gameOver = true;
            }
        }
    }

    private void checkFoodCollision() {
        if (snakeX[0] == foodX && snakeY[0] == foodY) {
            snakeLength++;
            score += 10;
            generateFood();
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw grid
        g2d.setColor(new Color(50, 50, 50));
        g2d.setStroke(new BasicStroke(0.5f));
        for (int i = 0; i <= WIDTH; i += UNIT_SIZE) {
            g2d.drawLine(i, 0, i, HEIGHT);
        }
        for (int i = 0; i <= HEIGHT; i += UNIT_SIZE) {
            g2d.drawLine(0, i, WIDTH, i);
        }

        // Draw snake
        for (int i = 0; i < snakeLength; i++) {
            if (i == 0) {
                g2d.setColor(new Color(0, 255, 0));
                g2d.fillRect(snakeX[i], snakeY[i], UNIT_SIZE, UNIT_SIZE);
                g2d.setColor(new Color(0, 200, 0));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRect(snakeX[i], snakeY[i], UNIT_SIZE, UNIT_SIZE);
            } else {
                g2d.setColor(new Color(0, 200, 0));
                g2d.fillRect(snakeX[i], snakeY[i], UNIT_SIZE, UNIT_SIZE);
                g2d.setColor(new Color(0, 150, 0));
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRect(snakeX[i], snakeY[i], UNIT_SIZE, UNIT_SIZE);
            }
        }

        // Draw food
        g2d.setColor(new Color(255, 50, 50));
        g2d.fillRect(foodX, foodY, UNIT_SIZE, UNIT_SIZE);
        g2d.setColor(new Color(255, 100, 100));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(foodX, foodY, UNIT_SIZE, UNIT_SIZE);

        // Draw score
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        g2d.drawString("Score: " + score, 10, 25);

        // Draw game over message
        if (gameOver) {
            g2d.setColor(new Color(0, 0, 0, 200));
            g2d.fillRect(0, 0, WIDTH, HEIGHT);
            
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Arial", Font.BOLD, 50));
            FontMetrics fm = g2d.getFontMetrics();
            String gameOverText = "GAME OVER";
            int x = (WIDTH - fm.stringWidth(gameOverText)) / 2;
            int y = ((HEIGHT - fm.getHeight()) / 2) + fm.getAscent();
            g2d.drawString(gameOverText, x, y);
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.PLAIN, 20));
            String finalScore = "Final Score: " + score;
            fm = g2d.getFontMetrics();
            x = (WIDTH - fm.stringWidth(finalScore)) / 2;
            y += 50;
            g2d.drawString(finalScore, x, y);
            
            String restartText = "Press SPACE to restart or ESCAPE to exit";
            fm = g2d.getFontMetrics();
            x = (WIDTH - fm.stringWidth(restartText)) / 2;
            y += 40;
            g2d.drawString(restartText, x, y);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (gameOver) {
            if (key == KeyEvent.VK_SPACE) {
                resetGame();
            } else if (key == KeyEvent.VK_ESCAPE) {
                System.exit(0);
            }
            return;
        }

        switch (key) {
            case KeyEvent.VK_UP:
                if (direction != 'D') {
                    nextDirection = 'U';
                }
                break;
            case KeyEvent.VK_DOWN:
                if (direction != 'U') {
                    nextDirection = 'D';
                }
                break;
            case KeyEvent.VK_LEFT:
                if (direction != 'R') {
                    nextDirection = 'L';
                }
                break;
            case KeyEvent.VK_RIGHT:
                if (direction != 'L') {
                    nextDirection = 'R';
                }
                break;
        }
    }

    private void resetGame() {
        snakeLength = 3;
        direction = 'R';
        nextDirection = 'R';
        gameOver = false;
        score = 0;
        
        snakeX[0] = WIDTH / 2;
        snakeY[0] = HEIGHT / 2;
        snakeX[1] = snakeX[0] - UNIT_SIZE;
        snakeY[1] = snakeY[0];
        snakeX[2] = snakeX[1] - UNIT_SIZE;
        snakeY[2] = snakeY[0];
        
        generateFood();
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}
}
