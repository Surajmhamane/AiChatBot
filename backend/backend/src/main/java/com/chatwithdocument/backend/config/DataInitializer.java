package com.chatwithdocument.backend.config;

import com.chatwithdocument.backend.entity.Role;
import com.chatwithdocument.backend.repository.RoleRepository;
import com.chatwithdocument.backend.util.RoleConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {

        seedRole(RoleConstants.ROLE_USER);
        seedRole(RoleConstants.ROLE_ADMIN);
    }

    private void seedRole(String roleName) {
        roleRepository.findByName(roleName)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName(roleName);
                    return roleRepository.save(role);
                });
    }
}