package com.example.fileplatform.security;

import com.example.fileplatform.config.JwtProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {
    @Test
    void createAndParseToken() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("test-secret-test-secret-test-secret-test-secret");
        properties.setExpirationMinutes(30);
        JwtTokenProvider provider = new JwtTokenProvider(properties);

        String token = provider.createToken(7L, "demo", "USER");

        assertThat(provider.parse(token).getSubject()).isEqualTo("demo");
        assertThat(provider.parse(token).get("userId", Long.class)).isEqualTo(7L);
        assertThat(provider.parse(token).get("role", String.class)).isEqualTo("USER");
    }
}
