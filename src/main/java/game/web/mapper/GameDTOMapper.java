package game.web.mapper;

import game.domain.model.Game;
import game.domain.model.State;
import game.domain.model.WinRatio;
import game.web.model.GameDTO;
import game.web.model.GameInfoDTO;
import game.web.model.WinRatioDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class GameDTOMapper {
    public GameDTO toGameDTO(Game game) {
        if (game == null) return null;
        return new GameDTO(game.getBoard().getMatrix(), game.getUuid(), game.isWithBot(), game.gameIsOver(),
                game.getState() == State.DRAW, game.firstIsWinner(), game.isFirstUserTurn());
    }

    public GameInfoDTO toGameInfoDTO(Game game) {
        return new GameInfoDTO(game.getUuid(), game.isWithBot(), game.gameIsOver(),
                game.getPlayersNum(), game.getMaxPlayersNum(), game.getCreationDate().toString());
    }

    public List<GameInfoDTO> toGameInfoDTOList(List<Game> gameList) {
        List<GameInfoDTO> gameInfoList = new ArrayList<>();
        for (Game game : gameList) {
            if (!game.gameIsOver())
                gameInfoList.add(toGameInfoDTO(game));
        }
        for (Game game : gameList) {
            if (game.gameIsOver())
                gameInfoList.add(toGameInfoDTO(game));
        }
        return gameInfoList;
    }

    public GameInfoDTO toGameInfoDTOCompleted(Game game, UUID userUuid) {
        return new GameInfoDTO(game.getUuid(), game.isWithBot(), game.gameIsOver(),
                game.userIsWinner(userUuid), game.getState() == State.DRAW, game.getCreationDate().toString());
    }

    public List<GameInfoDTO> toGameInfoDTOListCompleted(List<Game> gameList, UUID userUuid) {
        List<GameInfoDTO> gameInfoList = new ArrayList<>();
        for (Game game : gameList) {
            if (!game.gameIsOver())
                gameInfoList.add(toGameInfoDTOCompleted(game, userUuid));
        }
        for (Game game : gameList) {
            if (game.gameIsOver())
                gameInfoList.add(toGameInfoDTOCompleted(game, userUuid));
        }
        return gameInfoList;
    }

    public List<WinRatioDTO> toWinRatioDTOList(List<WinRatio> list) {
        List<WinRatioDTO> dtoList = new ArrayList<>();
        for (WinRatio winRatio : list) {
            dtoList.add(new WinRatioDTO(winRatio.getUserUuid().toString(), winRatio.getWinRatio()));
        }
        return dtoList;
    }
}
