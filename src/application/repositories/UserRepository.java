package application.repositories;

import domain.entities.User;

import java.util.Collection;
import java.util.Optional;

public interface UserRepository {
    void save(User user);
    Optional<User> findByEmail(String email);
    Collection<User> findAll();
}
