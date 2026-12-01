package com.hostel.security;

import com.hostel.config.AppProperties;
import com.hostel.user.entity.User;
import com.hostel.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultAdminBootstrap implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        AppProperties.Bootstrap.SuperAdmin cfg = appProperties.getBootstrap().getSuperadmin();
        if (!cfg.isEnabled()) {
            return;
        }
        if (userRepository.existsBySuperAdminTrue()) {
            return;
        }
        User admin = User.builder()
                .organizationId(1L)
                .username(cfg.getUsername())
                .email(cfg.getEmail())
                .passwordHash(passwordEncoder.encode(cfg.getPassword()))
                .fullName(cfg.getFullName())
                .superAdmin(true)
                .status("ACTIVE")
                .build();
        userRepository.save(admin);
        log.info("Bootstrapped initial super admin account '{}'", cfg.getUsername());
    }
}
