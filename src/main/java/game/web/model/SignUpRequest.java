package game.web.model;

import lombok.Data;

@Data
public class SignUpRequest {
    private String login;
    private String password;
}
