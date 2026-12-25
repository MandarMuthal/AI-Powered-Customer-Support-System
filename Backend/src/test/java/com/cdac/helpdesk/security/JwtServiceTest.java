package com.cdac.helpdesk.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cdac.helpdesk.entity.Role;
import com.cdac.helpdesk.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
    private static final String SECRET = "unit-test-secret-key-with-at-least-32-characters!";

    private final User user = User.builder().email("riya@example.com").fullName("Riya Sharma").role(Role.CUSTOMER).build();

    @Test
    void tokenContainsEmailRoleAndName() {
        JwtService jwt = new JwtService(SECRET, 60_000L);
        Claims c = jwt.parse(jwt.generate(user));
        assertThat(c.getSubject()).isEqualTo("riya@example.com");
        assertThat(c.get("role", String.class)).isEqualTo("CUSTOMER");
        assertThat(c.get("name", String.class)).isEqualTo("Riya Sharma");
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService jwt = new JwtService(SECRET, -1_000L);
        String token = jwt.generate(user);
        assertThatThrownBy(() -> jwt.parse(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        String token = new JwtService("a-completely-different-secret-of-32-plus-chars", 60_000L).generate(user);
        JwtService jwt = new JwtService(SECRET, 60_000L);
        assertThatThrownBy(() -> jwt.parse(token)).isInstanceOf(JwtException.class);
    }
}
