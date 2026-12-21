
package com.findora.service;

import com.findora.entity.AppUser;
import com.findora.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AppUser registerUser(
            String fullName,
            String email,
            String rawPassword) {

        if (appUserRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already registered!");
        }

        AppUser user = new AppUser();

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole("USER");

        return appUserRepository.save(user);
    }
}
