
package com.orbic.backend.auth;

public record RegisterRequest(
        String email,
        String password
) {
}
