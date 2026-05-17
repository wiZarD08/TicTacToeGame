package game.datasource.mapper;

import game.datasource.model.UserEntity;
import game.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserEntityMapper {
    @Mapping(target = "roles", ignore = true)
    User userEntityToUser(UserEntity userEntity);
}
