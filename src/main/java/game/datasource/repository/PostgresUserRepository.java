package game.datasource.repository;

import game.datasource.model.UserEntity;
import org.springframework.data.repository.ListCrudRepository;

import java.util.UUID;

public interface PostgresUserRepository extends ListCrudRepository<UserEntity, UUID> {
    UserEntity findByLogin(String login);
}
