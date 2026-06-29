package application.repositories;

import domain.entities.Course;

import java.util.Collection;
import java.util.Optional;

public interface CourseRepository {
    void save(Course course);
    Optional<Course> findByTitle(String title);
    Collection<Course> findAll();
}
