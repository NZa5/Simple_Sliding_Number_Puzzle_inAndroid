package com.example.hrd;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameEngine {
    private int[][] board;
    private int blankRow, blankCol;
    private int moveCount;
    private static final int SIZE = 4;

    public GameEngine() {
        board = new int[SIZE][SIZE];
        initBoard();
    }

    private void initBoard() {
        int num = 1;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (i == SIZE - 1 && j == SIZE - 1) {
                    board[i][j] = 0;
                } else {
                    board[i][j] = num++;
                }
            }
        }
        blankRow = SIZE - 1;
        blankCol = SIZE - 1;
        moveCount = 0;
    }

    public boolean move(int row, int col) {
        if ((Math.abs(row - blankRow) + Math.abs(col - blankCol)) == 1) {
            board[blankRow][blankCol] = board[row][col];
            board[row][col] = 0;
            blankRow = row;
            blankCol = col;
            moveCount++;
            return true;
        }
        return false;
    }

    private List<int[]> getNeighbors() {
        List<int[]> neighbors = new ArrayList<>();
        int[][] dirs = {{-1,0}, {1,0}, {0,-1}, {0,1}};
        for (int[] dir : dirs) {
            int r = blankRow + dir[0];
            int c = blankCol + dir[1];
            if (r >= 0 && r < SIZE && c >= 0 && c < SIZE) {
                neighbors.add(new int[]{r, c});
            }
        }
        return neighbors;
    }

    public void shuffle(int steps) {
        Random rand = new Random();
        for (int i = 0; i < steps; i++) {
            List<int[]> neighbors = getNeighbors();
            int[] tile = neighbors.get(rand.nextInt(neighbors.size()));
            move(tile[0], tile[1]);
        }
        moveCount = 0;
    }

    public boolean isWin() {
        int num = 1;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (i == SIZE - 1 && j == SIZE - 1) {
                    if (board[i][j] != 0) return false;
                } else {
                    if (board[i][j] != num++) return false;
                }
            }
        }
        return true;
    }

    public void reset() {
        initBoard();
    }

    public int getTile(int row, int col) { return board[row][col]; }
    public int getMoveCount() { return moveCount; }
    public int getSize() { return SIZE; }
}