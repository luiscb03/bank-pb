package com.pb.customer.infrastructure.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class BCryptPasswordHasherTest {

    private final BCryptPasswordHasher passwordHasher = new BCryptPasswordHasher();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    @Test
    void hashCanBeVerifiedWithoutStoringRawPassword() {
        String rawPassword = "sample-password";
        String hash = passwordHasher.hash(rawPassword);

        assertThat(hash).isNotEqualTo(rawPassword);
        assertThat(passwordEncoder.matches(rawPassword, hash)).isTrue();
    }
}