package game.domain.service;

import game.datasource.mapper.UserEntityMapper;
import game.datasource.model.UserEntity;
import game.datasource.repository.PostgresUserRepository;
import game.domain.model.User;
import game.web.model.SignUpRequest;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    @Autowired
    private PostgresUserRepository repository;
    @Autowired
    private UserEntityMapper mapper;
    @Autowired
    @Getter
    private PasswordEncoder encoder;

    public boolean registerUser(SignUpRequest signUpRequest) {
        if (repository.findByLogin(signUpRequest.getLogin()) != null) {
            return false;
        }
        repository.save(new UserEntity(signUpRequest.getLogin(), encoder.encode(signUpRequest.getPassword())));
        return true;
    }

    public User authorizeUser(String username) {
        UserEntity userEntity = repository.findByLogin(username);
        return (userEntity != null) ? mapper.userEntityToUser(userEntity) : null;
    }

    public List<String> getUserUuidList() {
        List<UserEntity> entityList = repository.findAll();
        List<String> list = new ArrayList<>();
        for (UserEntity userEntity : entityList) {
            list.add(userEntity.getUuid().toString());
        }
        return list;
    }

    public User getUserByUuid(UUID uuid) {
        Optional<UserEntity> userEntity = repository.findById(uuid);
        return userEntity.map(mapper::userEntityToUser).orElse(null);
    }
}
