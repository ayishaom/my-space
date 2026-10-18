
package com.orbic.backend.auth;

public record AuthResponse(
        Long id,
        String email
) {
    public static AuthResponse from(User user) {
        return new AuthResponse(user.getId(), user.getEmail());
    }
}
