package game.datasource.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.util.UUID;

@Data
@Entity
public class GameEntity {
    @Id
    private UUID uuid;
    private String board;
    private boolean withBot;
    private UUID firstUser;
    private UUID secondUser;
    private String state;
    private String creationDate;

    protected GameEntity() {
    }

    public GameEntity(UUID uuid, String board, boolean withBot, UUID firstUser,
                      UUID secondUser, String state, String creationDate) {
        this.uuid = uuid;
        this.board = board;
        this.withBot = withBot;
        this.firstUser = firstUser;
        this.secondUser = secondUser;
        this.state = state;
        this.creationDate = creationDate;
    }
}
