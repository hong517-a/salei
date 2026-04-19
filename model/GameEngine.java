package com.minesweeper.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameEngine {
    private int rows, cols, totalMines;
    private Cell[][] grid;
    private boolean gameOver;
    private boolean gameWon;
    private boolean firstMove;
    private Random random = new Random();

    public GameEngine(int rows, int cols, int totalMines) {
        this.rows = rows;
        this.cols = cols;
        this.totalMines = totalMines;
        this.firstMove = true;
        this.gameOver = false;
        this.gameWon = false;
        initializeGrid();
        placeMines();
        calculateNeighbors();
    }

    private void initializeGrid() {
        grid = new Cell[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                grid[i][j] = new Cell();
            }
        }
    }

    private void placeMines() {
        int placed = 0;
        while (placed < totalMines) {
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);
            if (!grid[r][c].isMined()) {
                grid[r][c].setMined(true);
                placed++;
            }
        }
    }

    private void calculateNeighbors() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c].isMined()) {
                    grid[r][c].setNeighborMines(-1);
                    continue;
                }
                int count = 0;
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        if (dr == 0 && dc == 0) continue;
                        int nr = r + dr, nc = c + dc;
                        if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc].isMined()) {
                            count++;
                        }
                    }
                }
                grid[r][c].setNeighborMines(count);
            }
        }
    }

    /** 确保第一次点击的区域完全空白 */
    public void ensureFirstSafeBlank(int row, int col) {
        if (!firstMove) return;
        firstMove = false;

        List<Point> safeZone = new ArrayList<>();
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int nr = row + dr;
                int nc = col + dc;
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                    safeZone.add(new Point(nr, nc));
                }
            }
        }

        List<Point> minePositions = new ArrayList<>();
        for (Point p : safeZone) {
            if (grid[p.x][p.y].isMined()) {
                minePositions.add(p);
                grid[p.x][p.y].setMined(false);
            }
        }

        int toPlace = minePositions.size();
        while (toPlace > 0) {
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);
            if (!grid[r][c].isMined() && !isInSafeZone(r, c, safeZone)) {
                grid[r][c].setMined(true);
                toPlace--;
            }
        }

        calculateNeighbors();
    }

    private boolean isInSafeZone(int r, int c, List<Point> safeZone) {
        for (Point p : safeZone) {
            if (p.x == r && p.y == c) return true;
        }
        return false;
    }

    public void openCell(int row, int col) {
        if (gameOver || gameWon) return;
        Cell cell = grid[row][col];
        if (cell.isRevealed() || cell.isFlagged()) return;

        if (cell.isMined()) {
            cell.setRevealed(true);
            gameOver = true;
            return;
        }

        revealEmpty(row, col);
        if (checkWin()) {
            gameWon = true;
        }
    }

    private void revealEmpty(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) return;
        Cell cell = grid[row][col];
        if (cell.isRevealed() || cell.isFlagged() || cell.isMined()) return;

        cell.setRevealed(true);
        if (cell.getNeighborMines() == 0) {
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) continue;
                    revealEmpty(row + dr, col + dc);
                }
            }
        }
    }

    public void toggleFlag(int row, int col) {
        if (gameOver || gameWon) return;
        Cell cell = grid[row][col];
        if (cell.isRevealed()) return;
        cell.setFlagged(!cell.isFlagged());
    }

    public void doubleClick(int row, int col) {
        if (gameOver || gameWon) return;
        Cell cell = grid[row][col];
        if (!cell.isRevealed() || cell.isMined()) return;

        int neighborMines = cell.getNeighborMines();
        if (neighborMines <= 0) return;

        int flagCount = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int nr = row + dr, nc = col + dc;
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                    if (grid[nr][nc].isFlagged()) flagCount++;
                }
            }
        }

        if (flagCount == neighborMines) {
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) continue;
                    int nr = row + dr, nc = col + dc;
                    if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                        Cell neighbor = grid[nr][nc];
                        if (!neighbor.isRevealed() && !neighbor.isFlagged()) {
                            if (neighbor.isMined()) {
                                neighbor.setRevealed(true);
                                gameOver = true;
                                return;
                            } else {
                                revealEmpty(nr, nc);
                            }
                        }
                    }
                }
            }
        }

        if (checkWin()) {
            gameWon = true;
        }
    }

    public boolean checkWin() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = grid[r][c];
                if (!cell.isMined() && !cell.isRevealed()) return false;
            }
        }
        return true;
    }

    public int getFlagCount() {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c].isFlagged()) count++;
            }
        }
        return count;
    }

    public Cell getCell(int row, int col) { return grid[row][col]; }
    public boolean isGameOver() { return gameOver; }
    public boolean isGameWon() { return gameWon; }
    public boolean isFirstMove() { return firstMove; }
}