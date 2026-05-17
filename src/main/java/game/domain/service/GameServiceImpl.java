package game.domain.service;

import game.datasource.mapper.GameEntityMapper;
import game.datasource.model.GameEntity;
import game.datasource.repository.PostgresGameRepository;
import game.domain.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class GameServiceImpl implements GameService {
    private final PostgresGameRepository repository;
    private final GameEntityMapper gameEntityMapper;

    @Autowired
    public GameServiceImpl(PostgresGameRepository repository, GameEntityMapper gameEntityMapper) {
        this.repository = repository;
        this.gameEntityMapper = gameEntityMapper;
    }

    @Override
    public UUID startGame(boolean withBot, UUID userUuid) {
        Game game = new Game();
        game.setWithBot(withBot);
        game.setFirstUser(userUuid);
        UUID gameUuid = game.getUuid();
        repository.save(gameEntityMapper.toGameEntity(game));
        return gameUuid;
    }

    @Override
    public boolean joinGame(UUID gameUuid, UUID userUuid) throws UnsupportedOperationException {
        Game game = getGame(gameUuid);
        boolean isOk = game.addNewUser(userUuid);
        update(game);
        return isOk;
    }

    @Override
    public Game getGame(UUID gameUuid) {
        Optional<GameEntity> gameEntity = repository.findById(gameUuid);
        return gameEntity.map(gameEntityMapper::toGameModel).orElse(null);
    }

    @Override
    public boolean playerMove(UUID gameUuid, int row, int col) {
        Game game = getGame(gameUuid);
        boolean moveDone = false;
        if (game.cellIsEmpty(row, col)) {
            if (game.newPlayerMove(row, col))
                moveDone = true;
        }
        update(game);
        return moveDone;
    }

    @Override
    public void botNextMove(UUID gameUuid) {
        Game game = getGame(gameUuid);
        minMaxAlg(game.getBoard(), true);
        game.getBoard().doPossibleMove(true, bestMoveNumber);
        game.setState(State.FIRST_PLAYER_TURN);
        update(game);
    }

    private int bestMoveNumber;

    private Winner minMaxAlg(Board board, boolean isMax) {
        Winner currentWinner = board.hasWinner();
        if (currentWinner != Winner.GAME_NOT_OVER) {
            return currentWinner;
        }
        int moveNum = 0;
        int bestMoveNum = 0;
        Winner winner = Winner.GAME_NOT_OVER;
        while (true) {
            Board nextBoard = board.getPossibleMove(isMax, moveNum);
            if (nextBoard != null) {
                Winner result = minMaxAlg(nextBoard, !isMax);
                if (winner == Winner.GAME_NOT_OVER)
                    winner = result;
                else {
                    if (isMax) {
                        if (result.num > winner.num && result != Winner.GAME_NOT_OVER) {
                            winner = result;
                            bestMoveNum = moveNum;
                        }
                    } else {
                        if (result.num < winner.num && result != Winner.GAME_NOT_OVER) {
                            winner = result;
                            bestMoveNum = moveNum;
                        }
                    }
                }
            } else break;
            moveNum++;
        }
        bestMoveNumber = bestMoveNum;
        return winner;
    }

    @Override
    public void gameOverCheck(UUID gameUuid) {
        Game game = getGame(gameUuid);
        game.checkWinner();
        update(game);
    }

    @Override
    public void update(Game game) {
        repository.save(gameEntityMapper.toGameEntity(game));
    }

    @Override
    public List<Game> getAllGames() {
        List<GameEntity> gameEntityList = repository.findAll();
        List<Game> gameList = new ArrayList<>();
        for (GameEntity gameEntity : gameEntityList) {
            gameList.add(gameEntityMapper.toGameModel(gameEntity));
        }
        return gameList;
    }

    @Override
    public List<UUID> getGameUuidListWithUser(UUID userUuid) {
        List<GameEntity> gameEntityList = repository.findByFirstUserOrSecondUser(userUuid, userUuid);
        List<UUID> uuidList = new ArrayList<>();
        for (GameEntity gameEntity : gameEntityList) {
            Game game = gameEntityMapper.toGameModel(gameEntity);
            if (!game.gameIsOver())
                uuidList.add(game.getUuid());
        }
        return uuidList;
    }

    @Override
    public List<Game> getAllCompletedGames(UUID userUuid) {
        List<GameEntity> gameEntityList = repository.findAllCompletedGamesByUser(userUuid);
        List<Game> gameList = new ArrayList<>();
        for (GameEntity gameEntity : gameEntityList) {
            gameList.add(gameEntityMapper.toGameModel(gameEntity));
        }
        return gameList;
    }

    public List<WinRatio> getFirstNBestPlayers(int N) {
        return repository.getWinRatioForBestNUsers(N);
    }
}
