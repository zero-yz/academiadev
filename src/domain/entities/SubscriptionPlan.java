package domain.entities;

public enum SubscriptionPlan {
    BASIC(3),
    PREMIUM(Integer.MAX_VALUE);

    private final int maxEnrollments;

    SubscriptionPlan(int maxEnrollments) {
        this.maxEnrollments = maxEnrollments;
    }

    public int getMaxEnrollments() {
        return maxEnrollments;
    }
}
