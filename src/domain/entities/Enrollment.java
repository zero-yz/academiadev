package domain.entities;

import domain.exceptions.BusinessException;

public class Enrollment {
    private final Student student;
    private final Course course;
    private int progress;

    public Enrollment(Student student, Course course) {
        this.student = student;
        this.course = course;
        this.progress = 0;
    }

    public void updateProgress(int value) {
        if (value < 0 || value > 100) {
            throw new BusinessException("O progresso deve ser entre 0 e 100.");
        }
        this.progress = value;
    }

    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public int getProgress() { return progress; }
}
