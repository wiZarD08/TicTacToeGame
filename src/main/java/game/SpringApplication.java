package game;

import game.datasource.model.UserEntity;
import game.datasource.repository.PostgresUserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.password.PasswordEncoder;

@EnableJpaRepositories
@SpringBootApplication
public class SpringApplication {
    public static void main(String[] args) {
        org.springframework.boot.SpringApplication.run(SpringApplication.class, args);
    }

    @Bean
    public ApplicationRunner loadUserData(PostgresUserRepository repo, PasswordEncoder passwordEncoder) {
        return (args -> {
            if (repo.findByLogin("user") == null)
                repo.save(new UserEntity("user", passwordEncoder.encode("a")));
        });
    }
}
