import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    int boardWidth = 320;
    int boardHeight = 640;

    Image backgroundImage; // For storing image objects
    Image birdImage;
    Image topPipeImage;
    Image bottomPipeImage;

    // BIRD CONFIGURATION
    int birdX = boardWidth / 8; // Bird positon on JPanel
    int birdY = boardHeight / 2;
    int birdWidth = 34; // Bird size configuration
    int birdHeight = 24;

    class Bird {
        int x = birdX;
        int y = birdY;
        int width = birdWidth;
        int height = birdHeight;
        Image img;

        Bird(Image img) {
            this.img = img;
        }
    }

    // PIPE CONFIGURATION
    int pipeX = boardWidth;
    int pipeY = 0;
    int pipeWidth = 58;
    int pipeHeigth = 512;

    class Pipe {
        int x = pipeX;
        int y = pipeY;
        int width = pipeWidth;
        int height = pipeHeigth;
        Image img;
        boolean passed = false;

        Pipe (Image img) {
            this.img = img;
        }
    }

    Bird bird;
    int birdVelocity = 0;
    int velocityX = -4;
    int velocityY = 0;
    int gravity = 1;

    ArrayList<Pipe> pipes;
    Random random = new Random();

    Timer gameLoop;
    Timer placePipeTimer;
    boolean gameOver = false;
    boolean startGame = false;
    double score = 0;

    FlappyBird() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setFocusable(true);
        setBackground(Color.blue);
        addKeyListener(this);

        backgroundImage = new ImageIcon(getClass().getResource("./flappybirdbg.png")).getImage();
        birdImage = new ImageIcon(getClass().getResource("./flappybird.png")).getImage();
        topPipeImage = new ImageIcon(getClass().getResource("./toppipe.png")).getImage();
        bottomPipeImage = new ImageIcon(getClass().getResource("./bottompipe.png")).getImage();

        pipes = new ArrayList<Pipe>();
        bird = new Bird(birdImage);
        gameLoop = new Timer(1000 / 60, this);

        placePipeTimer = new Timer(1500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                placePipes();
            }
        });
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        // Draw the background
        g.drawImage(backgroundImage, 0, 0, boardWidth, boardHeight, null);

        // Draw the bird
        g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);

        // Draw each pipe by using for loop
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }

        Font font = new Font("Arial", Font.PLAIN, 24);
        g.setColor(Color.white);
        g.setFont(font);
        FontMetrics metrics = g.getFontMetrics();

        int centerX = (boardWidth - metrics.stringWidth("Enter space to start game!")) / 2;
        int centerY = ((boardHeight - metrics.getHeight()) / 2) + metrics.getAscent();

        if (gameOver) {
            g.drawString("Game Over: " + String.valueOf((int) score), 10, 35);
        } else {
            g.drawString("Score: " + String.valueOf((int) score), 10, 35);
        }

        if (bird.y > boardHeight) {
            gameOver = true;
        }
    }

    public void placePipes () {
        // (0-1) * (pipeHeight / 2) -> (0-256)
        // 128
        // 0 - 128 - (0-256) -> (1/4 pipeHeigth - 3/4 pipeHeigth)

        int randomPipeY = (int) (pipeY - (pipeHeigth / 4) - (Math.random() * (pipeHeigth / 2)));
        int openingSpace = (pipeHeigth / 4) + 24;

        Pipe topPipe = new Pipe(topPipeImage);
        topPipe.y = randomPipeY;
        pipes.add(topPipe);

        Pipe bottomPipe = new Pipe(bottomPipeImage);
        bottomPipe.y = (randomPipeY + pipeHeigth) + openingSpace;
        pipes.add(bottomPipe);
    }

    public void move() {
        birdVelocity += 1;
        bird.y += birdVelocity;
        bird.y = Math.max(bird.y, 0); // Return maxium param value from param values

        // Moving each pipe by using for loop
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.x += velocityX;

            if (!pipe.passed && bird.x > (pipe.y + pipe.width)) {
                pipe.passed = true;
                score += 0.5;
            }

            if (collision(bird, pipe)) {
                gameOver = true;
            }
        }
    }

    public boolean collision(Bird a, Pipe b) {
        return a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();

        if (gameOver == true) {
            placePipeTimer.stop();
            gameLoop.stop();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (!startGame) {
                startGame = true;
                gameLoop.start();
                placePipeTimer.start();
            } else {
                birdVelocity = -12;
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}
}
