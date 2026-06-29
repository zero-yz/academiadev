package infrastructure.persistence;

import application.repositories.CourseRepository;
import domain.entities.Course;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class CourseRepositoryEmMemoria implements CourseRepository {
    private final Map<String, Course> store = new ConcurrentHashMap<>();

    @Override
    public void save(Course course) {
        store.put(course.getTitle().toLowerCase(), course);
    }

    @Override
    public Optional<Course> findByTitle(String title) {
        return Optional.ofNullable(store.get(title.toLowerCase()));
    }

    @Override
    public Collection<Course> findAll() {
        return store.values();
    }
}
