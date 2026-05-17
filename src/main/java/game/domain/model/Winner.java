package game.domain.model;

public enum Winner {
    FIRST_PLAYER(-1), SECOND_PLAYER(1), DRAW(0), GAME_NOT_OVER(2);
    public final int num;

    Winner(int num) {
        this.num = num;
    }
}
