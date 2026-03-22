package com.dat.ecommerce.service;

import com.dat.ecommerce.entity.User;
import com.dat.ecommerce.entity.UserRole;
import com.dat.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class UserServiceTests {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @AfterEach
    void cleanup() {
        userRepository.deleteAll();
    }

    @Test
    void createUser_hashesPasswordAndPersists() {
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("testuser@example.com");
        user.setPassword("plaintext123");
        user.setFullName("Test User");
        user.setPhone("0900000000");
        user.setAddress("Đà Nẵng");
        user.setRole(UserRole.USER);

        User saved = userService.createUser(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getPassword()).isNotEqualTo("plaintext123");
        assertThat(passwordEncoder.matches("plaintext123", saved.getPassword())).isTrue();

        User loaded = userService.getUserById(saved.getId());
        assertThat(loaded.getUsername()).isEqualTo("testuser");
        assertThat(loaded.getEmail()).isEqualTo("testuser@example.com");
    }

    @Test
    void updateUser_updatesFieldsAndPassword() {
        User origin = new User();
        origin.setUsername("origin");
        origin.setEmail("origin@example.com");
        origin.setPassword("originpass");
        origin.setRole(UserRole.USER);
        User saved = userService.createUser(origin);

        User update = new User();
        update.setEmail("changed@example.com");
        update.setPassword("newpass123");

        User updated = userService.updateUser(saved.getId(), update);

        assertThat(updated.getEmail()).isEqualTo("changed@example.com");
        assertThat(passwordEncoder.matches("newpass123", updated.getPassword())).isTrue();
    }

    @Test
    void deleteUser_removesUser() {
        User user = new User();
        user.setUsername("deleteme");
        user.setEmail("deleteme@example.com");
        user.setPassword("abc123");
        userService.createUser(user);

        User loaded = userService.getUserById(user.getId());
        userService.deleteUser(loaded.getId());

        assertThat(userRepository.findById(loaded.getId())).isEmpty();
    }

    @Test
    void createUser_withoutPassword_throws() {
        User user = new User();
        user.setUsername("nopass");
        user.setEmail("nopass@example.com");

        assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> {
            userService.createUser(user);
        });
    }
}
