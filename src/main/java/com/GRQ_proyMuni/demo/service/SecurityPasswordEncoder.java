package com.GRQ_proyMuni.demo.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SecurityPasswordEncoder implements PasswordEncoder {

    private final PasswordService passwordService;

    public SecurityPasswordEncoder(PasswordService passwordService) {
        this.passwordService = passwordService;
    }

    @Override
    public String encode(CharSequence rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("La contraseña no puede ser nula.");
        }
        return passwordService.hash(rawPassword.toString());
    }

    @Override
    public boolean matches(
            CharSequence rawPassword,
            String encodedPassword) {

        return rawPassword != null && passwordService.matches(
                rawPassword.toString(),
                encodedPassword
        );
    }

    @Override
    public boolean upgradeEncoding(String encodedPassword) {
        return !passwordService.isEncoded(encodedPassword);
    }
}