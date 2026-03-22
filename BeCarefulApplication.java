package com.testingSecurity.beCareful;

import com.testingSecurity.beCareful.book.BookRepository;
import com.testingSecurity.beCareful.role.Role;
import com.testingSecurity.beCareful.role.RoleRepository;
import com.testingSecurity.beCareful.user.User;
import com.testingSecurity.beCareful.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@EnableScheduling
public class BeCarefulApplication {

public static void main(String[] args) {
    SpringApplication.run(BeCarefulApplication.class, args);
}
    @Bean
    public CommandLineRunner commandLineRunner(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            BookRepository bookRepository
    ) {
        return args -> {
            createRoleIfNotExists(roleRepository, "ROLE_USER");
            createRoleIfNotExists(roleRepository, "ROLE_LIBRARIAN");
            createRoleIfNotExists(roleRepository, "ROLE_ADMIN");
            createRoleIfNotExists(roleRepository, "ROLE_SUPER_ADMIN");

            Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
            Role superAdminRole = roleRepository.findByName("ROLE_SUPER_ADMIN").orElseThrow();
            Role librarianRole = roleRepository.findByName("ROLE_LIBRARIAN").orElseThrow();

            createDefaultUserIfMissing(
                    userRepository,
                    passwordEncoder,
                    "System",
                    "Admin",
                    "admin@library.com",
                    "000000000000000",
                    "Admin@123",
                    List.of(adminRole, superAdminRole)
            );

            createDefaultUserIfMissing(
                    userRepository,
                    passwordEncoder,
                    "Main",
                    "Librarian",
                    "librarian@library.com",
                    "111111111111111",
                    "Lib@123A",
                    List.of(librarianRole)
            );

            
        };
    }

    private void createRoleIfNotExists(RoleRepository roleRepository, String roleName) {
        roleRepository.findByName(roleName)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName(roleName);
                    return roleRepository.save(role);
                });
    }

    private void createDefaultUserIfMissing(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            String firstName,
            String lastName,
            String email,
            String phoneNumber,
            String rawPassword,
            List<Role> roles
    ) {
        var existing = userRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent()) {
            User user = existing.get();
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setEnabled(true);
            user.setLocked(false);
            user.setExpired(false);
            user.setCredentialsNonExpired(true);
            user.setPhoneNumber(phoneNumber);
            user.setEmailVerified(true);
            user.setPhoneVerified(true);
            user.setRoles(roles);
            userRepository.save(user);
            return;
        }

        User user = User.builder()
                .FirstName(firstName)
                .LastName(lastName)
                .dataOfBirth(LocalDateTime.now())
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .emailVerified(true)
                .phoneNumber(phoneNumber)
                .phoneVerified(true)
                .locked(false)
                .enabled(true)
                .isCredentialsNonExpired(true)
                .expired(false)
                .createdAt(LocalDateTime.now())
                .roles(roles)
                .build();

        userRepository.save(user);
    }

  

    private void ensureSuperAdminExists(UserRepository userRepository, Role superAdminRole) {
        List<User> superAdmins = userRepository.findDistinctByRoles_Name("ROLE_SUPER_ADMIN");
        if (!superAdmins.isEmpty()) {
            return;
        }

        List<User> admins = userRepository.findDistinctByRoles_Name("ROLE_ADMIN");
        if (admins.isEmpty()) {
            return;
        }

        User firstAdmin = admins.stream()
                .sorted((a, b) -> {
                    if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
                    if (a.getCreatedAt() == null) return 1;
                    if (b.getCreatedAt() == null) return -1;
                    return a.getCreatedAt().compareTo(b.getCreatedAt());
                })
                .findFirst()
                .orElse(admins.get(0));

        List<Role> roles = firstAdmin.getRoles();
        boolean alreadySuper = roles.stream().anyMatch(r -> "ROLE_SUPER_ADMIN".equals(r.getName()));
        if (!alreadySuper) {
            roles.add(superAdminRole);
            firstAdmin.setRoles(roles);
            userRepository.save(firstAdmin);
        }
    }


}
