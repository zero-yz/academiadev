package domain.entities;

import domain.exceptions.EnrollmentException;

public class Student extends User {
    private SubscriptionPlan subscriptionPlan;

    public Student(String name, String email, SubscriptionPlan subscriptionPlan) {
        super(name, email);
        this.subscriptionPlan = subscriptionPlan;
    }

    public void canEnroll(long activeEnrollments) {
        if (activeEnrollments >= subscriptionPlan.getMaxEnrollments()) {
            throw new EnrollmentException(
                "Limite de matriculas atingido para o plano " + subscriptionPlan.name() +
                " (maximo: " + subscriptionPlan.getMaxEnrollments() + ")."
            );
        }
    }

    public SubscriptionPlan getSubscriptionPlan() { return subscriptionPlan; }

    public void setSubscriptionPlan(SubscriptionPlan subscriptionPlan) {
        this.subscriptionPlan = subscriptionPlan;
    }

    @Override
    public boolean isAdmin() {
        return false;
    }
}
