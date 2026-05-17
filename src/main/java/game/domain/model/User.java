package game.domain.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class User {
    private UUID uuid;
    private String login;
    private String password;
    private List<Role> roles = new ArrayList<>(List.of(new Role()));
}
