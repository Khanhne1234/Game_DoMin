package vn.edu.domin.model;

public record User(long id, String username, Role role) {
    public enum Role {
        PLAYER,
        ADMIN
    }

    public User(long id, String username) {
        this(id, username, Role.PLAYER);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
