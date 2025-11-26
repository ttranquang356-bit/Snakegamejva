/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package javaapplication18;

/**
 *
 * @author ASUS
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

class GamePanel extends JPanel implements ActionListener {
    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 25;
    static final int GAME_UNITS = (SCREEN_WIDTH*SCREEN_HEIGHT)/(UNIT_SIZE*UNIT_SIZE);
    int DELAY;
    final int x[] = new int[GAME_UNITS];
    final int y[] = new int[GAME_UNITS];
    int bodyParts = 6;
    int applesEaten;
    int level = 1;
    int appleX;
    int appleY;
    char direction = 'R';
    boolean running = false;
    Timer timer;
    Random random;

    public GamePanel(int delay) {
        this.DELAY = delay;
        random = new Random();
        this.setPreferredSize(new Dimension(SCREEN_WIDTH,SCREEN_HEIGHT));
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        startGame();
    }

    public void startGame() {
        newApple();
        running = true;
        timer = new Timer(DELAY,this);
        timer.start();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if(running) {
            // Vẽ thức ăn
            g.setColor(Color.red);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            // Vẽ rắn
            for(int i = 0; i < bodyParts; i++) {
                if(i == 0) { 
                    g.setColor(Color.yellow);
                    g.fillOval(x[i], y[i], UNIT_SIZE, UNIT_SIZE); // Đầu rắn
                    g.setColor(Color.black);
                    g.fillOval(x[i]+5, y[i]+5, UNIT_SIZE/4, UNIT_SIZE/4); // Mắt
                } else {
                    // Gradient cho thân rắn
                    Graphics2D g2 = (Graphics2D) g;
                    GradientPaint gp = new GradientPaint(x[i], y[i], new Color(45,180,0),
                                                         x[i]+UNIT_SIZE, y[i]+UNIT_SIZE, new Color(0,100,0));
                    g2.setPaint(gp);
                    g2.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 10,10);
                }
            }

            // Điểm số và level
            g.setColor(Color.white);
            g.setFont(new Font("Ink Free",Font.BOLD,25));
            g.drawString("Score: "+applesEaten, 10, 25);
            g.drawString("Level: "+level, 10, 55);
        } else {
            gameOver(g);
        }
    }

    public void newApple() {
        appleX = random.nextInt((int)(SCREEN_WIDTH/UNIT_SIZE))*UNIT_SIZE;
        appleY = random.nextInt((int)(SCREEN_HEIGHT/UNIT_SIZE))*UNIT_SIZE;
    }

    public void move() {
        for(int i = bodyParts; i > 0; i--) {
            x[i] = x[i-1];
            y[i] = y[i-1];
        }
        switch(direction) {
            case 'U': y[0] = y[0] - UNIT_SIZE; break;
            case 'D': y[0] = y[0] + UNIT_SIZE; break;
            case 'L': x[0] = x[0] - UNIT_SIZE; break;
            case 'R': x[0] = x[0] + UNIT_SIZE; break;
        }
    }

    public void checkApple() {
        if((x[0] == appleX) && (y[0] == appleY)) {
            bodyParts++;
            applesEaten++;
            newApple();

            // Tăng level mỗi 5 điểm
            if(applesEaten % 5 == 0) {
                level++;
                DELAY = Math.max(40, DELAY-10); // tăng tốc rắn
                timer.setDelay(DELAY);
            }
        }
    }

    public void checkCollisions() {
        for(int i = bodyParts; i > 0; i--) {
            if((x[0] == x[i]) && (y[0] == y[i])) running = false;
        }
        if(x[0] < 0 || x[0] >= SCREEN_WIDTH || y[0] < 0 || y[0] >= SCREEN_HEIGHT) running = false;
        if(!running) {
            timer.stop();
        }
    }

    public void gameOver(Graphics g) {
        g.setColor(Color.red);
        g.setFont(new Font("Ink Free",Font.BOLD,75));
        g.drawString("GAME OVER", SCREEN_WIDTH/6, SCREEN_HEIGHT/2);
        g.setFont(new Font("Ink Free",Font.BOLD,25));
        g.drawString("Score: "+applesEaten + " Level: "+level, SCREEN_WIDTH/3, SCREEN_HEIGHT/2 + 50);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch(e.getKeyCode()) {
                case KeyEvent.VK_LEFT: if(direction != 'R') direction = 'L'; break;
                case KeyEvent.VK_RIGHT: if(direction != 'L') direction = 'R'; break;
                case KeyEvent.VK_UP: if(direction != 'D') direction = 'U'; break;
                case KeyEvent.VK_DOWN: if(direction != 'U') direction = 'D'; break;
            }
        }
    }
}

class GameFrame extends JFrame {
    GameFrame(int delay) {
        this.add(new GamePanel(delay));
        this.setTitle("Snake Game");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);
        this.pack();
        this.setVisible(true);
        this.setLocationRelativeTo(null);
    }
}

public class SnakeGame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String[] options = {"Easy", "Medium", "Hard"};
            int choice = JOptionPane.showOptionDialog(null, "Choose difficulty", "Snake Game",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[1]);
            
            int initialDelay;
            if(choice == 0) initialDelay = 150;      // Easy
            else if(choice == 1) initialDelay = 100; // Medium
            else initialDelay = 60;                  // Hard
            
            new GameFrame(initialDelay);
        });
    }
}

