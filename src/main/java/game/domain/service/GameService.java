package game.domain.service;

import game.domain.model.Game;
import game.domain.model.WinRatio;

import java.util.List;
import java.util.UUID;

public interface GameService {
    UUID startGame(boolean withBot, UUID userUuid);

    boolean joinGame(UUID gameUuid, UUID userUuid);

    Game getGame(UUID gameUuid);

    boolean playerMove(UUID gameUuid, int row, int col);

    void botNextMove(UUID gameUuid);

    void gameOverCheck(UUID gameUuid);

    void update(Game game);

    List<Game> getAllGames();

    List<UUID> getGameUuidListWithUser(UUID userUuid);

    List<Game> getAllCompletedGames(UUID userUuid);

    List<WinRatio> getFirstNBestPlayers(int N);
}
