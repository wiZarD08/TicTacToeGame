package game.datasource.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.util.UUID;

@Data
@Entity
public class UserEntity {
    @Id
    private UUID uuid;

    @Column(unique = true, nullable = false)
    private String login;

    @Column(nullable = false)
    private String password;

    protected UserEntity() {
    }

    public UserEntity(String login, String password) {
        uuid = UUID.randomUUID();
        this.login = login;
        this.password = password;
    }
}
