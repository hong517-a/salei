package com.minesweeper.model;

public class Cell {
    private boolean mined;
    private boolean flagged;
    private boolean revealed;
    private int neighborMines;

    public boolean isMined() { return mined; }
    public void setMined(boolean mined) { this.mined = mined; }

    public boolean isFlagged() { return flagged; }
    public void setFlagged(boolean flagged) { this.flagged = flagged; }

    public boolean isRevealed() { return revealed; }
    public void setRevealed(boolean revealed) { this.revealed = revealed; }

    public int getNeighborMines() { return neighborMines; }
    public void setNeighborMines(int neighborMines) { this.neighborMines = neighborMines; }
}