package game.web.model;

import lombok.Getter;

import java.util.UUID;

@Getter
public class GameInfoDTO {
    private final String uuid;
    private final boolean isWithBot;
    private final boolean gameIsOver;
    private int playersNum;
    private int maxPlayersNum;
    private boolean youWinner;
    private boolean draw;
    private final String date;

    public GameInfoDTO(UUID uuid, boolean isWithBot, boolean gameIsOver,
                       int playersNum, int maxPlayersNum, String date) {
        this.uuid = uuid.toString();
        this.isWithBot = isWithBot;
        this.gameIsOver = gameIsOver;
        this.playersNum = playersNum;
        this.maxPlayersNum = maxPlayersNum;
        this.date = date;
    }

    public GameInfoDTO(UUID uuid, boolean isWithBot, boolean gameIsOver,
                       boolean youWinner, boolean draw, String date) {
        this.uuid = uuid.toString();
        this.isWithBot = isWithBot;
        this.gameIsOver = gameIsOver;
        this.youWinner = youWinner;
        this.draw = draw;
        this.date = date;
    }
}
