package com.sichen.test;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;

public class SnakeGame extends JPanel implements ActionListener {
    private final int BOARD_WIDTH = 600;
    private final int BOARD_HEIGHT = 600;
    private final int UNIT_SIZE = 25;
    private final int GAME_UNITS = (BOARD_WIDTH * BOARD_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    private final int DELAY = 100;

    private ArrayList<Point> snake;
    private Point food;
    private char direction = 'R'; // R-右, L-左, U-上, D-下
    private boolean running = false;
    private Timer timer;
    private Random random;
    private int score = 0;

    public SnakeGame() {
        random = new Random();
        this.setPreferredSize(new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());

        startGame();
    }

    public void startGame() {
        snake = new ArrayList<>();
        // 初始化蛇的位置
        snake.add(new Point(0, 0));
        snake.add(new Point(UNIT_SIZE, 0));
        snake.add(new Point(UNIT_SIZE * 2, 0));

        newFood();
        running = true;
        timer = new Timer(DELAY, this);
        timer.start();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (running) {
            // 绘制网格线（可选）
            g.setColor(Color.GRAY);
            for (int i = 0; i < BOARD_HEIGHT / UNIT_SIZE; i++) {
                g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, BOARD_HEIGHT);
                g.drawLine(0, i * UNIT_SIZE, BOARD_WIDTH, i * UNIT_SIZE);
            }

            // 绘制食物
            g.setColor(Color.RED);
            g.fillOval(food.x, food.y, UNIT_SIZE, UNIT_SIZE);

            // 绘制蛇
            for (int i = 0; i < snake.size(); i++) {
                if (i == snake.size() - 1) {
                    // 蛇头
                    g.setColor(Color.GREEN);
                } else {
                    // 蛇身
                    g.setColor(new Color(45, 180, 0));
                }
                g.fillRect(snake.get(i).x, snake.get(i).y, UNIT_SIZE, UNIT_SIZE);
            }

            // 显示分数
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Score: " + score, 
                (BOARD_WIDTH - metrics.stringWidth("Score: " + score)) / 2, 
                g.getFont().getSize());
        } else {
            gameOver(g);
        }
    }

    public void newFood() {
        int x = random.nextInt(BOARD_WIDTH / UNIT_SIZE) * UNIT_SIZE;
        int y = random.nextInt(BOARD_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
        food = new Point(x, y);
    }

    public void move() {
        Point newHead = new Point(snake.get(snake.size() - 1));

        switch (direction) {
            case 'U':
                newHead.y -= UNIT_SIZE;
                break;
            case 'D':
                newHead.y += UNIT_SIZE;
                break;
            case 'L':
                newHead.x -= UNIT_SIZE;
                break;
            case 'R':
                newHead.x += UNIT_SIZE;
                break;
        }

        snake.add(newHead);

        // 检查是否吃到食物
        if ((newHead.x == food.x) && (newHead.y == food.y)) {
            score++;
            newFood();
        } else {
            snake.remove(0); // 移除尾部
        }
    }

    public void checkFood() {
        // 这个方法在move方法中已经处理了
    }

    public void checkCollisions() {
        Point head = snake.get(snake.size() - 1);
        
        // 检查是否撞到身体
        for (int i = 0; i < snake.size() - 1; i++) {
            if ((head.x == snake.get(i).x) && (head.y == snake.get(i).y)) {
                running = false;
            }
        }

        // 检查是否撞到边界
        if (head.x < 0 || head.x >= BOARD_WIDTH || head.y < 0 || head.y >= BOARD_HEIGHT) {
            running = false;
        }

        if (!running) {
            timer.stop();
        }
    }

    public void gameOver(Graphics g) {
        // 显示最终分数
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("Score: " + score, 
            (BOARD_WIDTH - metrics1.stringWidth("Score: " + score)) / 2, 
            g.getFont().getSize());

        // 游戏结束文字
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Game Over", 
            (BOARD_WIDTH - metrics2.stringWidth("Game Over")) / 2, 
            BOARD_HEIGHT / 2);

        // 重新开始提示
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        FontMetrics metrics3 = getFontMetrics(g.getFont());
        g.drawString("Press SPACE to restart", 
            (BOARD_WIDTH - metrics3.stringWidth("Press SPACE to restart")) / 2, 
            BOARD_HEIGHT / 2 + 60);
    }

    public void restartGame() {
        score = 0;
        direction = 'R';
        startGame();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkFood();
            checkCollisions();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') {
                        direction = 'L';
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') {
                        direction = 'R';
                    }
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') {
                        direction = 'U';
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') {
                        direction = 'D';
                    }
                    break;
                case KeyEvent.VK_SPACE:
                    if (!running) {
                        restartGame();
                    }
                    break;
            }
        }
    }
}