package game.domain.model;

import lombok.Getter;
import lombok.Setter;

@Setter
public class Board {
    @Getter
    private static final int WIDTH = 3;
    @Getter
    private static final int HIGH = 3;
    private static final int FIRST_PLAYER_MOVE = 1;
    private static final int SECOND_PLAYER_MOVE = 2;
    private static final int EMPTY = 0;
    @Getter
    private int[][] matrix = new int[HIGH][WIDTH];

    public Board() {
    }

    public Board(int[][] matrix) {
        this.matrix = matrix;
    }

    public int get(int row, int col) {
        return matrix[row][col];
    }

    public void setPlayerMove(int row, int col, boolean isFirst) {
        matrix[row][col] = (isFirst) ? FIRST_PLAYER_MOVE : SECOND_PLAYER_MOVE;
    }

    public Board getPossibleMove(boolean botMove, int number) {
        Board board = new Board(getCopy(this.matrix));
        if (!board.doPossibleMove(botMove, number)) return null;
        return board;
    }

    public boolean doPossibleMove(boolean botMove, int number) {
        boolean placeFound = false;
        for (int i = 0; i < HIGH; i++) {
            for (int u = 0; u < WIDTH; u++) {
                if (matrix[i][u] == EMPTY) {
                    if (number <= 0) {
                        matrix[i][u] = botMove ? SECOND_PLAYER_MOVE : FIRST_PLAYER_MOVE;
                        placeFound = true;
                        break;
                    }
                    number--;
                }
            }
            if (placeFound) break;
        }
        return placeFound;
    }

    private int[][] getCopy(int[][] orig) {
        int[][] copy = new int[HIGH][WIDTH];
        for (int i = 0; i < HIGH; i++)
            System.arraycopy(orig[i], 0, copy[i], 0, WIDTH);
        return copy;
    }

    public Winner hasWinner() {
        boolean result;
        int move = 0;

        for (int i = 0; i < HIGH; i++) {
            result = true;
            for (int u = 0; u < WIDTH - 1; u++) {
                if (matrix[i][u] != matrix[i][u + 1] || matrix[i][u] == EMPTY) {
                    result = false;
                    break;
                }
                move = matrix[i][u];
            }
            if (result) return getWinner(move);
        }
        for (int i = 0; i < WIDTH; i++) {
            result = true;
            for (int u = 0; u < HIGH - 1; u++) {
                if (matrix[u][i] != matrix[u + 1][i] || matrix[u][i] == EMPTY) {
                    result = false;
                    break;
                }
                move = matrix[u][i];
            }
            if (result) return getWinner(move);
        }
        result = true;
        for (int i = 0; i < WIDTH - 1; i++) {
            if (matrix[i][i] != matrix[i + 1][i + 1] || matrix[i][i] == EMPTY) {
                result = false;
                break;
            }
            move = matrix[i][i];
        }
        if (result) return getWinner(move);

        result = true;

        for (int i = 0, u = WIDTH - 1; i < HIGH - 1 && u > 0; i++, u--) {
            if (matrix[i][u] != matrix[i + 1][u - 1] || matrix[i][u] == EMPTY) {
                result = false;
                break;
            }
            move = matrix[i][u];
        }
        if (result) return getWinner(move);

        for (int i = 0; i < HIGH; i++) {
            for (int u = 0; u < WIDTH; u++) {
                if (matrix[i][u] == EMPTY) {
                    result = true;
                    break;
                }
            }
        }
        if (!result) return Winner.DRAW;

        return Winner.GAME_NOT_OVER;
    }

    private Winner getWinner(int move) {
        return (move == FIRST_PLAYER_MOVE) ? Winner.FIRST_PLAYER : Winner.SECOND_PLAYER;
    }
}
