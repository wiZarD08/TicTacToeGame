package game.web.model;

import lombok.Getter;

import java.util.UUID;

@Getter
public class GameDTO {
    private final String uuid;
    private final int[][] matrix;
    private final boolean isWithBot;
    private final boolean gameIsOver;
    private final boolean draw;
    private final boolean firstIsWinner;
    private final boolean turnOfFirst;

    public GameDTO(int[][] matrix, UUID uuid, boolean isWithBot, boolean gameIsOver, boolean isDraw, boolean firstIsWinner, boolean turnOfFirst) {
        this.matrix = matrix;
        this.uuid = uuid.toString();
        this.isWithBot = isWithBot;
        this.gameIsOver = gameIsOver;
        this.draw = isDraw;
        this.firstIsWinner = firstIsWinner;
        this.turnOfFirst = turnOfFirst;
    }
}
