package game.web.controller;

import game.domain.model.Game;
import game.domain.model.User;
import game.domain.model.WinRatio;
import game.domain.service.GameService;
import game.domain.service.UserService;
import game.security.AuthorizationService;
import game.web.mapper.GameDTOMapper;
import game.web.mapper.UserDTOMapper;
import game.web.model.GameDTO;
import game.web.model.GameInfoDTO;
import game.web.model.UserDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
public class GameController {
    private final GameService gameService;
    private final UserService userService;
    private final GameDTOMapper gameDTOMapper;
    private final UserDTOMapper userDTOMapper;
    private final AuthorizationService authorizationService;

    @Autowired
    public GameController(GameService gameService, UserService userService,
                          GameDTOMapper gameDTOMapper, UserDTOMapper userDTOMapper,
                          AuthorizationService authorizationService) {
        this.gameService = gameService;
        this.userService = userService;
        this.gameDTOMapper = gameDTOMapper;
        this.userDTOMapper = userDTOMapper;
        this.authorizationService = authorizationService;
    }

    @GetMapping("/game")
    public String createGamePage() {
        return "create";
    }

    @GetMapping("/game/create/bot")
    public String createGameWithBot() {
        UUID userUuid = (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        UUID gameId = gameService.startGame(true, userUuid);
        return "redirect:/game/" + gameId;
    }

    @GetMapping("/game/create/multiPlayer")
    public String createGameMultiPlayer() {
        UUID userUuid = (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        UUID gameId = gameService.startGame(false, userUuid);
        return "redirect:/game/" + gameId;
    }

    @GetMapping("game/{gameId}")
    public String gamePage(@PathVariable UUID gameId, Model model) {
        if (gameService.getGame(gameId) == null) {
            model.addAttribute("errorMessage", "Game is not found");
            return "error";
        }
        UUID userUuid = (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!gameService.joinGame(gameId, userUuid)) {
            model.addAttribute("errorMessage", "Game is already full");
            return "error";
        }
        return "game";
    }

    @GetMapping("game/{gameId}/init")
    @ResponseBody
    public Map<String, Object> getInitData(@PathVariable UUID gameId) {
        Map<String, Object> response = new HashMap<>();
        UUID userUuid = (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        response.put("firstPlayer", gameService.getGame(gameId).isFirstPlayer(userUuid));
        response.put("game", gameDTOMapper.toGameDTO(gameService.getGame(gameId)));
        return response;
    }

    @MessageMapping("/game/{gameId}/move")
    @SendTo("/topic/game/{gameId}")
    public GameDTO move(@DestinationVariable UUID gameId,
                        @RequestBody(required = false) Map<String, Integer> request) {
        if (gameService.playerMove(gameId, request.get("row"), request.get("col"))) {
            Game game = gameService.getGame(gameId);
            if (game.isWithBot()) {
                gameService.botNextMove(gameId);
            } else {
                game.nextUserTurn();
                gameService.update(game);
            }
            gameService.gameOverCheck(gameId);
        }
        return gameDTOMapper.toGameDTO(gameService.getGame(gameId));
    }

    @GetMapping("/game/gameList")
    public String viewListOfGames(Model model) {
        List<GameInfoDTO> gameInfoList = gameDTOMapper.toGameInfoDTOList(gameService.getAllGames());
        model.addAttribute("list", gameInfoList);
        return "gameList";
    }

    @GetMapping("/game/userInfo")
    public String viewListOfUserUuids(Model model) {
        List<String> gameInfoList = userService.getUserUuidList();
        model.addAttribute("list", gameInfoList);
        return "userInfo";
    }

    @GetMapping("/game/userInfo/{userId}")
    @ResponseBody
    public UserDTO getUserInfo(@PathVariable String userId) {
        User user;
        try {
            user = userService.getUserByUuid(UUID.fromString(userId));
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (user == null) return null;
        List<UUID> gameList = gameService.getGameUuidListWithUser(UUID.fromString(userId));
        return userDTOMapper.userToUserDTO(user, gameList);
    }

    @GetMapping("/game/completed")
    public String viewListOfCompletedGames(Model model, HttpServletRequest request) {
        UUID userId = authorizationService.getUserIdFromRequestCookie(request);
        if (userId == null) return "error";
        List<Game> gameList = gameService.getAllCompletedGames(userId);
        model.addAttribute("list", gameDTOMapper.toGameInfoDTOListCompleted(gameList, userId));
        model.addAttribute("onlyCompleted", true);
        return "gameList";
    }

    @GetMapping("/game/topBestUsers/{N}")
    public String getListOfNBestUsers(@PathVariable int N, Model model) {
        List<WinRatio> list = gameService.getFirstNBestPlayers(N);
        model.addAttribute("list", gameDTOMapper.toWinRatioDTOList(list));
        return "topUsers";
    }
}
