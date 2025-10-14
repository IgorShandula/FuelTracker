package com.example.fueltracker.repository;

import com.example.fueltracker.entity.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.autoconfigure.orm.jpa.*;
import org.springframework.test.context.*;

import java.util.*;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private UserEntity testUser1;
    private UserEntity testUser2;
    private UserEntity testUser3;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        testUser1 = UserEntity.builder()
                .displayName("John Doe")
                .email("john.doe@example.com")
                .passwordHash("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVh.ow6SMO")
                .build();
        testUser2 = UserEntity.builder()
                .displayName("Jane Smith")
                .email("jane.smith@example.com")
                .passwordHash("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVh.ow6SMO")
                .build();
        testUser3 = UserEntity.builder()
                .displayName("Bob Johnson")
                .email("bob.johnson@example.com")
                .passwordHash("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVh.ow6SMO")
                .build();

        testUser1 = entityManager.persistAndFlush(testUser1);
        testUser2 = entityManager.persistAndFlush(testUser2);
        testUser3 = entityManager.persistAndFlush(testUser3);
    }

    @Test
    void testFindAll_ShouldReturnAllUsers() {
        // When
        List<UserEntity> users = userRepository.findAll();

        // Then
        assertThat(users).hasSize(3);
        assertThat(users).extracting(UserEntity::getEmail)
                .containsExactlyInAnyOrder(
                        "john.doe@example.com",
                        "jane.smith@example.com",
                        "bob.johnson@example.com"
                );
    }

    @Test
    void testFindById_WhenUserExists_ShouldReturnUser() {
        // When
        Optional<UserEntity> foundUser = userRepository.findById(testUser1.getId());

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getEmail()).isEqualTo("john.doe@example.com");
        assertThat(foundUser.get().getDisplayName()).isEqualTo("John Doe");
    }

    @Test
    void testFindById_WhenUserDoesNotExist_ShouldReturnEmpty() {
        // When
        Optional<UserEntity> foundUser = userRepository.findById(999L);

        // Then
        assertThat(foundUser).isEmpty();
    }

    @Test
    void testFindByEmail_WhenEmailExists_ShouldReturnUser() {
        // When
        Optional<UserEntity> foundUser = userRepository.findByEmail("john.doe@example.com");

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getDisplayName()).isEqualTo("John Doe");
        assertThat(foundUser.get().getId()).isEqualTo(testUser1.getId());
    }

    @Test
    void testFindByEmail_WhenEmailDoesNotExist_ShouldReturnEmpty() {
        // When
        Optional<UserEntity> foundUser = userRepository.findByEmail("nonexistent@example.com");

        // Then
        assertThat(foundUser).isEmpty();
    }

    @Test
    void testSave_WhenNewUser_ShouldPersistUser() {
        // Given
        UserEntity newUser = UserEntity.builder()
                .displayName("Alice Williams")
                .email("alice@example.com")
                .passwordHash("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVh.ow6SMO")
                .build();

        // When
        UserEntity savedUser = userRepository.save(newUser);
        entityManager.flush();

        // Then
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getDisplayName()).isEqualTo("Alice Williams");
        assertThat(savedUser.getEmail()).isEqualTo("alice@example.com");
        assertThat(savedUser.getPasswordHash()).isNotEmpty();
        assertThat(savedUser.getCreatedAt()).isNotNull();
        assertThat(savedUser.getUpdatedAt()).isNotNull();

        UserEntity foundUser = entityManager.find(UserEntity.class, savedUser.getId());
        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getEmail()).isEqualTo("alice@example.com");
    }

    @Test
    void testSave_WhenUpdatingExistingUser_ShouldUpdateUser() {
        // Given
        testUser1.setDisplayName("John Updated");
        testUser1.setEmail("john.updated@example.com");

        // When
        UserEntity updatedUser = userRepository.save(testUser1);
        entityManager.flush();
        entityManager.clear(); // Clear persistence context to force a fresh read

        // Then
        assertThat(updatedUser.getId()).isEqualTo(testUser1.getId());
        assertThat(updatedUser.getDisplayName()).isEqualTo("John Updated");
        assertThat(updatedUser.getEmail()).isEqualTo("john.updated@example.com");

        // Re-fetch from database to verify persistence
        UserEntity refetchedUser = entityManager.find(UserEntity.class, testUser1.getId());
        assertThat(refetchedUser.getDisplayName()).isEqualTo("John Updated");
        assertThat(refetchedUser.getEmail()).isEqualTo("john.updated@example.com");
    }

    @Test
    void testDeleteById_ShouldRemoveUser() {
        // When
        userRepository.deleteById(testUser1.getId());
        entityManager.flush();

        // Then
        Optional<UserEntity> deletedUser = userRepository.findById(testUser1.getId());
        assertThat(deletedUser).isEmpty();
        assertThat(userRepository.findAll()).hasSize(2);
    }

    @Test
    void testExistsById_WhenUserExists_ShouldReturnTrue() {
        // When
        boolean exists = userRepository.existsById(testUser1.getId());

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void testExistsById_WhenUserDoesNotExist_ShouldReturnFalse() {
        // When
        boolean exists = userRepository.existsById(999L);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void testExistsByEmail_WhenEmailExists_ShouldReturnTrue() {
        // When
        boolean exists = userRepository.existsByEmail("john.doe@example.com");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void testExistsByEmail_WhenEmailDoesNotExist_ShouldReturnFalse() {
        // When
        boolean exists = userRepository.existsByEmail("nonexistent@example.com");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void testUniqueEmailConstraint_ShouldPreventDuplicates() {
        // Given
        UserEntity duplicateEmailUser = UserEntity.builder()
                .displayName("Another User")
                .email("john.doe@example.com")
                .passwordHash("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVh.ow6SMO")
                .build();

        // When/Then
        try {
            userRepository.save(duplicateEmailUser);
            entityManager.flush();
            // Should throw an exception
            assertThat(true).isFalse(); // Fail if no exception
        } catch (Exception e) {
            // Expected exception
            assertThat(e).isNotNull();
        }
    }

    @Test
    void testTimestamps_ShouldBeSetAutomatically() {
        // Given
        UserEntity newUser = UserEntity.builder()
                .displayName("Test User")
                .email("test@example.com")
                .passwordHash("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVh.ow6SMO")
                .build();

        // When
        UserEntity savedUser = userRepository.save(newUser);
        entityManager.flush();

        // Then
        assertThat(savedUser.getCreatedAt()).isNotNull();
        assertThat(savedUser.getUpdatedAt()).isNotNull();
        // Compare timestamps with tolerance (they should be very close, within the same second)
        assertThat(savedUser.getCreatedAt()).isBeforeOrEqualTo(savedUser.getUpdatedAt());
        assertThat(savedUser.getCreatedAt().getYear()).isEqualTo(savedUser.getUpdatedAt().getYear());
        assertThat(savedUser.getCreatedAt().getMonth()).isEqualTo(savedUser.getUpdatedAt().getMonth());
        assertThat(savedUser.getCreatedAt().getDayOfMonth()).isEqualTo(savedUser.getUpdatedAt().getDayOfMonth());
        assertThat(savedUser.getCreatedAt().getHour()).isEqualTo(savedUser.getUpdatedAt().getHour());
        assertThat(savedUser.getCreatedAt().getMinute()).isEqualTo(savedUser.getUpdatedAt().getMinute());
        assertThat(savedUser.getCreatedAt().getSecond()).isEqualTo(savedUser.getUpdatedAt().getSecond());
    }

    @Test
    void testPasswordHash_ShouldBeStoredCorrectly() {
        // When
        Optional<UserEntity> foundUser = userRepository.findById(testUser1.getId());

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getPasswordHash()).isNotNull();
        assertThat(foundUser.get().getPasswordHash()).startsWith("$2a$");
        assertThat(foundUser.get().getPasswordHash().length()).isGreaterThan(50);
    }
}
