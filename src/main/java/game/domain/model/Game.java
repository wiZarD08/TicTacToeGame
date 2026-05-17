package game.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
public class Game {
    private final UUID uuid;
    private final Board board;
    @Setter
    private boolean isWithBot;
    @Setter
    private UUID firstUser;
    @Setter
    private UUID secondUser;
    @Setter
    private State state = State.FIRST_PLAYER_TURN;
    private final LocalDate creationDate;

    public Game() {
        uuid = UUID.randomUUID();
        board = new Board();
        creationDate = LocalDate.now();
    }

    public Game(UUID uuid, int[][] matrix, boolean isWithBot,
                UUID firstUser, UUID secondUser, State state, LocalDate creationDate) {
        this.uuid = uuid;
        this.board = new Board(matrix);
        this.isWithBot = isWithBot;
        this.firstUser = firstUser;
        this.secondUser = secondUser;
        this.state = state;
        this.creationDate = creationDate;
    }

    public boolean addNewUser(UUID userUuid) throws UnsupportedOperationException {
        if (isWithBot) {
            return firstUser != null && firstUser.equals(userUuid);
        } else {
            if (firstUser == null) firstUser = userUuid;
            else if (!firstUser.equals(userUuid)) {
                if (secondUser == null) secondUser = userUuid;
                else return secondUser.equals(userUuid);
            }
        }
        return true;
    }

    public void nextUserTurn() {
        if (state == State.FIRST_PLAYER_TURN) state = State.SECOND_PLAYER_TURN;
        else if (state == State.SECOND_PLAYER_TURN) state = State.FIRST_PLAYER_TURN;
    }

    public boolean cellIsEmpty(int row, int col) {
        if (row >= 0 && row < Board.getHIGH() &&
                col >= 0 && col < Board.getWIDTH()) {
            return board.get(row, col) == 0;
        }
        return false;
    }

    public boolean newPlayerMove(int row, int col) {
        if (state == State.FIRST_PLAYER_TURN)
            board.setPlayerMove(row, col, true);
        else if (state == State.SECOND_PLAYER_TURN)
            board.setPlayerMove(row, col, false);
        else return false;
        return true;
    }

    public void checkWinner() {
        Winner winner = board.hasWinner();
        if (winner == Winner.FIRST_PLAYER) state = State.FIRST_PLAYER_WINNER;
        else if (winner == Winner.SECOND_PLAYER) state = State.SECOND_PLAYER_WINNER;
        else if (winner == Winner.DRAW) {
            state = State.DRAW;
        }
    }

    // true if first player is winner, other cases false
    public boolean firstIsWinner() {
        return state == State.FIRST_PLAYER_WINNER && firstUser != null;
    }

    public boolean userIsWinner(UUID userUuid) {
        return (state == State.FIRST_PLAYER_WINNER && firstUser != null && firstUser.toString().equals(userUuid.toString())) ||
                (state == State.SECOND_PLAYER_WINNER && secondUser != null && secondUser.toString().equals(userUuid.toString()));
    }

    public boolean gameIsOver() {
        return state != State.FIRST_PLAYER_TURN && state != State.SECOND_PLAYER_TURN;
    }

    public boolean isFirstUserTurn() {
        return state == State.FIRST_PLAYER_TURN && firstUser != null;
    }

    public boolean isFirstPlayer(UUID userUuid) {
        return firstUser != null && firstUser.equals(userUuid);
    }

    public int getPlayersNum() {
        int num = 0;
        if (firstUser != null) num++;
        if (secondUser != null) num++;
        return num;
    }

    public int getMaxPlayersNum() {
        if (isWithBot) return 1;
        return 2;
    }
}
