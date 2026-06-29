package infrastructure.persistence;

import application.repositories.UserRepository;
import domain.entities.User;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepositoryEmMemoria implements UserRepository {
    private final Map<String, User> store = new ConcurrentHashMap<>();

    @Override
    public void save(User user) {
        store.put(user.getEmail().toLowerCase(), user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(store.get(email.toLowerCase()));
    }

    @Override
    public Collection<User> findAll() {
        return store.values();
    }
}
