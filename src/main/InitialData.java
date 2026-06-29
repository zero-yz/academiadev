package main;

import application.repositories.CourseRepository;
import application.repositories.UserRepository;
import domain.entities.*;
import domain.enums.DifficultyLevel;

public class InitialData {
    public static void popular(CourseRepository courseRepo, UserRepository userRepo) {
        courseRepo.save(new Course(
            "Java Basico",
            "Fundamentos da linguagem Java",
            "Prof. Carlos Lima",
            20,
            DifficultyLevel.BEGINNER
        ));
        courseRepo.save(new Course(
            "Estrutura de Dados em C",
            "Listas, pilhas, filas e arvores",
            "Prof. Giovanni",
            40,
            DifficultyLevel.INTERMEDIATE
        ));
        courseRepo.save(new Course(
            "Clean Architecture na Pratica",
            "Aplicando arquitetura limpa em projetos reais",
            "Prof. Otavio Lemos",
            60,
            DifficultyLevel.ADVANCED
        ));
        courseRepo.save(new Course(
            "Python para Iniciantes",
            "Primeiros passos com Python",
            "Prof. Renata Souza",
            15,
            DifficultyLevel.BEGINNER
        ));
        courseRepo.save(new Course(
            "APIs REST com Spring Boot",
            "Desenvolvimento de APIs profissionais",
            "Prof. Otavio Lemos",
            50,
            DifficultyLevel.ADVANCED
        ));

        userRepo.save(new Admin("Admin", "admin@academiadev.com"));
        userRepo.save(new Student("Eduardo Costa", "eduardo@email.com", SubscriptionPlan.BASIC));
        userRepo.save(new Student("Ana Beatriz", "ana@email.com", SubscriptionPlan.PREMIUM));
        userRepo.save(new Student("Lucas Mendes", "lucas@email.com", SubscriptionPlan.BASIC));
    }
}
