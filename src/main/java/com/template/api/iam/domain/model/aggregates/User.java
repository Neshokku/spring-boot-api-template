package com.template.api.iam.domain.model.aggregates;

import java.util.Locale;

import com.template.api.iam.domain.model.valueobjects.AccountRole;
import com.template.api.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends AuditableAbstractAggregateRoot<User> {
    @Column(nullable = false, unique = true, length = 15)
    private String username;

    @Column(nullable = false, length = 100)
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountRole role;

    @Column(nullable = false)
    private boolean active = true;

    public User(String username, String passwordHash, AccountRole role) {
        this.username = normalize(username);
        this.passwordHash = requireNonBlank(passwordHash, "passwordHash");
        this.role = role == null ? AccountRole.PLAYER : role;
    }

    /** Registro público: siempre PLAYER. */
    public static User registerPlayer(String username, String passwordHash) {
        return new User(username, passwordHash, AccountRole.PLAYER);
    }

    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = requireNonBlank(newPasswordHash, "passwordHash");
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isAdmin() {
        return role == AccountRole.ADMIN;
    }

    private static String normalize(String username) {
        return requireNonBlank(username, "username").strip().toLowerCase(Locale.ROOT);
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}
