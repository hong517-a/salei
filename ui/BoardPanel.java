package com.minesweeper.ui;

import com.minesweeper.model.Cell;
import com.minesweeper.model.GameEngine;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class BoardPanel extends JPanel implements MouseListener {
    private static final int CELL_SIZE = 30;

    private GameEngine engine;
    private int rows, cols, mines;
    private Point lastClickPos = null;
    private Timer glowTimer;
    private CoolMinesweeper parent;

    public BoardPanel(int rows, int cols, int mines, CoolMinesweeper parent) {
        this.rows = rows;
        this.cols = cols;
        this.mines = mines;
        this.parent = parent;
        setPreferredSize(new Dimension(cols * CELL_SIZE, rows * CELL_SIZE));
        setOpaque(false);
        addMouseListener(this);
        engine = new GameEngine(rows, cols, mines);

        glowTimer = new Timer(150, e -> {
            lastClickPos = null;
            repaint();
        });
        glowTimer.setRepeats(false);
    }

    public void resetGame(int rows, int cols, int mines) {
        this.rows = rows;
        this.cols = cols;
        this.mines = mines;
        setPreferredSize(new Dimension(cols * CELL_SIZE, rows * CELL_SIZE));
        engine = new GameEngine(rows, cols, mines);
        parent.setGameActive(false);
        parent.setElapsedSecondsText(0);
        lastClickPos = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int x = c * CELL_SIZE;
                int y = r * CELL_SIZE;
                Cell cell = engine.getCell(r, c);

                if (cell.isRevealed()) {
                    drawRevealedCell(g2, cell, x, y);
                } else {
                    drawCoveredCell(g2, cell, x, y);
                }

                g2.setColor(Color.DARK_GRAY);
                g2.drawRect(x, y, CELL_SIZE, CELL_SIZE);
            }
        }

        // 绘制点击光晕
        if (lastClickPos != null) {
            drawGlowEffect(g2);
        }

        // 游戏状态显示
        updateGameStatus(g2);
    }

    private void drawRevealedCell(Graphics2D g2, Cell cell, int x, int y) {
        g2.setColor(new Color(240, 240, 255));
        g2.fillRect(x, y, CELL_SIZE, CELL_SIZE);

        if (cell.isMined()) {
            drawMine(g2, x, y);
        } else {
            int neighbor = cell.getNeighborMines();
            if (neighbor > 0) {
                drawNumber(g2, neighbor, x, y);
            }
        }
    }

    private void drawCoveredCell(Graphics2D g2, Cell cell, int x, int y) {
        g2.setColor(new Color(100, 100, 120));
        g2.fillRect(x, y, CELL_SIZE, CELL_SIZE);
        g2.setColor(new Color(80, 80, 100));
        g2.fill3DRect(x, y, CELL_SIZE, CELL_SIZE, true);

        if (cell.isFlagged()) {
            drawFlag(g2, x, y);
        }
    }

    private void drawMine(Graphics2D g2, int x, int y) {
        g2.setColor(Color.RED);
        g2.fillRect(x, y, CELL_SIZE, CELL_SIZE);
        g2.setColor(Color.BLACK);
        g2.fillOval(x + 8, y + 8, 14, 14);
        g2.setColor(Color.WHITE);
        g2.drawLine(x + 10, y + 10, x + 20, y + 20);
        g2.drawLine(x + 20, y + 10, x + 10, y + 20);
    }

    private void drawNumber(Graphics2D g2, int number, int x, int y) {
        g2.setColor(getNumberColor(number));
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        String text = String.valueOf(number);
        FontMetrics fm = g2.getFontMetrics();
        int textX = x + (CELL_SIZE - fm.stringWidth(text)) / 2;
        int textY = y + (CELL_SIZE + fm.getAscent()) / 2 - 2;
        g2.drawString(text, textX, textY);
    }

    private void drawFlag(Graphics2D g2, int x, int y) {
        g2.setColor(Color.RED);
        g2.fillRect(x + 8, y + 5, 4, 15);
        g2.setColor(Color.BLACK);
        g2.fillPolygon(new int[]{x + 12, x + 20, x + 12},
                new int[]{y + 5, y + 10, y + 15}, 3);
    }

    private void drawGlowEffect(Graphics2D g2) {
        int x = lastClickPos.x * CELL_SIZE;
        int y = lastClickPos.y * CELL_SIZE;
        g2.setColor(new Color(255, 255, 0, 100));
        g2.setStroke(new BasicStroke(3));
        g2.drawOval(x + 2, y + 2, CELL_SIZE - 4, CELL_SIZE - 4);
        g2.setStroke(new BasicStroke(1));
    }

    private void updateGameStatus(Graphics2D g2) {
        if (engine.isGameOver() && !engine.isGameWon()) {
            drawAllMines(g2);
            parent.setResetButtonText("💀");
        } else if (engine.isGameWon()) {
            parent.setResetButtonText("🏆");
            drawFireworks(g2);
        } else {
            parent.setResetButtonText("😊");
        }
    }

    private void drawAllMines(Graphics2D g2) {
        g2.setColor(new Color(255, 0, 0, 100));
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = engine.getCell(r, c);
                if (cell.isMined() && !cell.isFlagged()) {
                    int x = c * CELL_SIZE;
                    int y = r * CELL_SIZE;
                    g2.fillOval(x + 10, y + 10, 10, 10);
                }
            }
        }
    }

    private void drawFireworks(Graphics2D g2) {
        long time = System.currentTimeMillis();
        Random rand = new Random(time);
        for (int i = 0; i < 30; i++) {
            int x = rand.nextInt(getWidth());
            int y = rand.nextInt(getHeight());
            int size = rand.nextInt(8) + 3;
            Color c = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
            g2.setColor(c);
            g2.fillOval(x, y, size, size);
        }
    }

    private Color getNumberColor(int num) {
        switch (num) {
            case 1: return Color.BLUE;
            case 2: return new Color(0, 128, 0);
            case 3: return Color.RED;
            case 4: return new Color(0, 0, 128);
            case 5: return new Color(128, 0, 0);
            case 6: return Color.CYAN;
            case 7: return Color.MAGENTA;
            default: return Color.BLACK;
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (engine.isGameOver() || engine.isGameWon()) return;

        int col = e.getX() / CELL_SIZE;
        int row = e.getY() / CELL_SIZE;
        if (row < 0 || row >= rows || col < 0 || col >= cols) return;

        if (SwingUtilities.isLeftMouseButton(e)) {
            handleLeftClick(row, col, e.getClickCount());
        } else if (SwingUtilities.isRightMouseButton(e)) {
            handleRightClick(row, col);
        }
    }

    private void handleLeftClick(int row, int col, int clickCount) {
        if (!parent.isGameActive()) {
            parent.setGameActive(true);
            parent.getSwingTimer().start();
        }

        if (engine.isFirstMove()) {
            engine.ensureFirstSafeBlank(row, col);
        }

        if (clickCount == 2) {
            engine.doubleClick(row, col);
        } else {
            engine.openCell(row, col);
        }

        lastClickPos = new Point(col, row);
        glowTimer.restart();

        if (engine.isGameOver() || engine.isGameWon()) {
            parent.setGameActive(false);
            parent.getSwingTimer().stop();
            if (engine.isGameOver() && !engine.isGameWon()) {
                parent.shakeWindow();
            }
        }

        parent.updateMinesLabel(parent.getMines() - engine.getFlagCount());
        repaint();
    }

    private void handleRightClick(int row, int col) {
        engine.toggleFlag(row, col);
        Toolkit.getDefaultToolkit().beep();
        parent.updateMinesLabel(parent.getMines() - engine.getFlagCount());
        repaint();
        if (engine.checkWin()) {
            parent.setGameActive(false);
            parent.getSwingTimer().stop();
            repaint();
        }
    }

    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}