package game.datasource.repository;

import game.datasource.model.GameEntity;
import game.domain.model.WinRatio;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PostgresGameRepository extends ListCrudRepository<GameEntity, UUID> {
    List<GameEntity> findByFirstUserOrSecondUser(UUID user1, UUID user2);

    @Query("SELECT g FROM GameEntity" +
            " g WHERE (g.firstUser = :user OR g.secondUser = :user) " +
            "AND (g.state = 'FIRST_PLAYER_WINNER' OR g.state = 'SECOND_PLAYER_WINNER' OR g.state = 'DRAW')")
    List<GameEntity> findAllCompletedGamesByUser(@Param("user") UUID user);

    @Query(value = "SELECT user_uuid,\n" +
            "CASE WHEN COUNT(CASE WHEN winner = FALSE THEN 1 END) = 0\n" +  // avoid div by zero
            "          THEN COUNT(CASE WHEN winner = TRUE THEN 1 END)\n" +
            "     ELSE COUNT(CASE WHEN winner = TRUE THEN 1 END)::FLOAT\n" + // count float win ratio
            "          / COUNT(CASE WHEN winner = FALSE THEN 1 END)\n" +
            "END AS win_ratio\n" +
            "FROM(\n" +
            "SELECT first_user AS user_uuid,\n" +         // table with first users
            "CASE WHEN (state = 'FIRST_PLAYER_WINNER') THEN TRUE\n" +  // true if user won
            "ELSE FALSE END AS winner FROM game_entity\n" +            // else false
            "WHERE first_user IS NOT NULL AND state != 'FIRST_PLAYER_TURN' AND state != 'SECOND_PLAYER_TURN'\n" +
            "UNION ALL\n" +
            "SELECT second_user AS user_uuid,\n" +        // same table with second users
            "CASE WHEN (state = 'SECOND_PLAYER_WINNER') THEN TRUE\n" +
            "ELSE FALSE END AS winner FROM game_entity\n" +
            "WHERE second_user IS NOT NULL AND state != 'FIRST_PLAYER_TURN' AND state != 'SECOND_PLAYER_TURN'\n" +
            ") AS all_game_results\n" +
            "GROUP BY user_uuid\n" +
            "ORDER BY win_ratio DESC\n" +
            "LIMIT :#{#N};",
            nativeQuery = true)
    List<WinRatio> getWinRatioForBestNUsers(@Param("N") int num);
}
