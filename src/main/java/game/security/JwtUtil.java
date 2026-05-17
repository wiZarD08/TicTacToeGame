package game.security;

import game.domain.model.User;
import game.domain.service.UserService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class JwtUtil {
    @Autowired
    private UserService userService;

    public JwtAuthentication createAuthentication(Claims claims) {
        User user = userService.getUserByUuid(UUID.fromString(claims.getSubject()));
        List<GrantedAuthority> list = user.getRoles().stream().map(x -> (GrantedAuthority) x).toList();
        return new JwtAuthentication(list, user.getUuid(), user.getPassword());
    }
}
