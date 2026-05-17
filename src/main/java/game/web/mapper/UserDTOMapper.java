package game.web.mapper;

import game.domain.model.User;
import game.web.model.UserDTO;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class UserDTOMapper {
    public UserDTO userToUserDTO(User user, List<UUID> games) {
        return new UserDTO(user.getUuid(), user.getLogin(), games);
    }
}
