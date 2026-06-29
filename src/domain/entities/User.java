package domain.entities;

public abstract class User {
    private final String name;
    private final String email;

    protected User(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }

    public abstract boolean isAdmin();
}
