package spring.internship.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import spring.internship.exception.BusinessException;
import spring.internship.model.Role;
import spring.internship.model.User;
import spring.internship.repository.RoleRepository;
import spring.internship.repository.UserRepository;

// prépare le compte de connexion d'un étudiant ou d'un enseignant
@Component
class AccountFactory {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    AccountFactory(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // le compte est enregistré en cascade avec la personne
    User newAccount(String username, String password, String roleName) {
        String name = username == null ? "" : username.trim();
        if (name.isEmpty() || name.length() > 50) {
            throw new BusinessException("The username must have 1 to 50 characters");
        }
        // 72 octets : limite de BCrypt
        if (password == null || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException("The password must have 8 to 72 characters");
        }
        if (userRepository.existsById(name)) {
            throw new BusinessException("This username is already used");
        }
        Role role = roleRepository.findById(roleName)
                .orElseThrow(() -> new IllegalStateException("Missing role " + roleName));
        return new User(name, passwordEncoder.encode(password), true, List.of(role));
    }
}
