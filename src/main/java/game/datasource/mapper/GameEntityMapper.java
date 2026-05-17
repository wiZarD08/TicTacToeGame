package game.datasource.mapper;

import game.datasource.model.GameEntity;
import game.domain.model.Board;
import game.domain.model.Game;
import game.domain.model.State;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class GameEntityMapper {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public GameEntity toGameEntity(Game game) {
        int[][] matrix = game.getBoard().getMatrix();
        StringBuilder boardStr = new StringBuilder();
        for (int i = 0; i < Board.getHIGH(); i++) {
            for (int u = 0; u < Board.getWIDTH(); u++) {
                boardStr.append((char) (matrix[i][u] + '0'));
            }
        }
        return new GameEntity(game.getUuid(), boardStr.toString(), game.isWithBot(), game.getFirstUser(),
                game.getSecondUser(), game.getState().toString(), game.getCreationDate().toString());
    }

    public Game toGameModel(GameEntity gameEntity) {
        String boardStr = gameEntity.getBoard();

        int[][] matrix = new int[Board.getWIDTH()][Board.getHIGH()];
        for (int i = 0; i < Board.getHIGH(); i++) {
            for (int u = 0; u < Board.getWIDTH(); u++) {
                matrix[i][u] = boardStr.charAt(i * 3 + u) - '0';
            }
        }
        return new Game(gameEntity.getUuid(), matrix, gameEntity.isWithBot(), gameEntity.getFirstUser(),
                gameEntity.getSecondUser(), State.valueOf(gameEntity.getState()),
                LocalDate.parse(gameEntity.getCreationDate(), formatter));
    }
}
