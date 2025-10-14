package com.example.fueltracker.service;

import com.example.fueltracker.dto.*;
import com.example.fueltracker.entity.*;
import com.example.fueltracker.exception.*;
import com.example.fueltracker.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;
import org.mockito.*;
import org.mockito.junit.jupiter.*;
import org.springframework.security.crypto.password.*;

import java.time.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private UserEntity testUser;
    private UserRequest testUserRequest;
    private String encodedPassword;

    @BeforeEach
    void setUp() {
        encodedPassword = "$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVh.ow6SMO";

        testUser = UserEntity.builder()
                .id(1L)
                .displayName("John Doe")
                .email("john.doe@example.com")
                .passwordHash(encodedPassword)
                .build();
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());

        testUserRequest = new UserRequest("John Doe", "john.doe@example.com", "password123");
    }

    @Test
    void getAllUsers_ShouldReturnAllUsers() {
        // Given
        UserEntity user2 = UserEntity.builder()
                .id(2L)
                .displayName("Jane Smith")
                .email("jane.smith@example.com")
                .passwordHash(encodedPassword)
                .build();
        user2.setCreatedAt(LocalDateTime.now());
        user2.setUpdatedAt(LocalDateTime.now());

        List<UserEntity> users = Arrays.asList(testUser, user2);
        when(userRepository.findAll()).thenReturn(users);

        // When
        List<UserResponse> responses = userService.getAllUsers();

        // Then
        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals("John Doe", responses.get(0).getDisplayName());
        assertEquals("john.doe@example.com", responses.get(0).getEmail());
        assertEquals("Jane Smith", responses.get(1).getDisplayName());
        assertEquals("jane.smith@example.com", responses.get(1).getEmail());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void getUserById_WhenUserExists_ShouldReturnUser() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When
        UserResponse response = userService.getUserById(1L);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John Doe", response.getDisplayName());
        assertEquals("john.doe@example.com", response.getEmail());
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getUserById_WhenUserDoesNotExist_ShouldThrowException() {
        // Given
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(999L)
        );
        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userRepository, times(1)).findById(999L);
    }

    @Test
    void getUserByEmail_WhenEmailExists_ShouldReturnUser() {
        // Given
        when(userRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(testUser));

        // When
        UserResponse response = userService.getUserByEmail("john.doe@example.com");

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John Doe", response.getDisplayName());
        assertEquals("john.doe@example.com", response.getEmail());
        verify(userRepository, times(1)).findByEmail("john.doe@example.com");
    }

    @Test
    void getUserByEmail_WhenEmailDoesNotExist_ShouldThrowException() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserByEmail("nonexistent@example.com")
        );
        assertEquals("User not found with email: nonexistent@example.com", exception.getMessage());
        verify(userRepository, times(1)).findByEmail("nonexistent@example.com");
    }

    @Test
    void createUser_WithValidData_ShouldSaveAndReturnUser() {
        // Given
        when(userRepository.existsByEmail("john.doe@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn(encodedPassword);
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // When
        UserResponse response = userService.createUser(testUserRequest);

        // Then
        assertNotNull(response);
        assertEquals("John Doe", response.getDisplayName());
        assertEquals("john.doe@example.com", response.getEmail());
        verify(userRepository, times(1)).existsByEmail("john.doe@example.com");
        verify(passwordEncoder, times(1)).encode("password123");
        verify(userRepository, times(1)).save(any(UserEntity.class));
    }

    @Test
    void createUser_WithExistingEmail_ShouldThrowException() {
        // Given
        when(userRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(testUserRequest)
        );
        assertEquals("Email already exists: john.doe@example.com", exception.getMessage());
        verify(userRepository, times(1)).existsByEmail("john.doe@example.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void updateUser_WhenUserExists_ShouldUpdateAndReturnUser() {
        // Given
        UserRequest updateRequest = new UserRequest(
                "John Updated",
                "john.updated@example.com",
                "newpassword123"
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("john.updated@example.com")).thenReturn(false);
        when(passwordEncoder.encode("newpassword123")).thenReturn(encodedPassword);
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // When
        UserResponse response = userService.updateUser(1L, updateRequest);

        // Then
        assertNotNull(response);
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).existsByEmail("john.updated@example.com");
        verify(passwordEncoder, times(1)).encode("newpassword123");
        verify(userRepository, times(1)).save(any(UserEntity.class));
    }

    @Test
    void updateUser_WithSameEmail_ShouldNotCheckEmailExists() {
        // Given
        UserRequest updateRequest = new UserRequest(
                "John Updated",
                "john.doe@example.com",  // Same email
                "newpassword123"
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("newpassword123")).thenReturn(encodedPassword);
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // When
        UserResponse response = userService.updateUser(1L, updateRequest);

        // Then
        assertNotNull(response);
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, never()).existsByEmail(anyString()); // Should not check email
        verify(passwordEncoder, times(1)).encode("newpassword123");
        verify(userRepository, times(1)).save(any(UserEntity.class));
    }

    @Test
    void updateUser_WithoutPassword_ShouldNotUpdatePassword() {
        // Given
        UserRequest updateRequest = new UserRequest(
                "John Updated",
                "john.doe@example.com",
                null  // No password
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // When
        UserResponse response = userService.updateUser(1L, updateRequest);

        // Then
        assertNotNull(response);
        verify(userRepository, times(1)).findById(1L);
        verify(passwordEncoder, never()).encode(anyString()); // Should not encode password
        verify(userRepository, times(1)).save(any(UserEntity.class));
    }

    @Test
    void updateUser_WithExistingEmail_ShouldThrowException() {
        // Given
        UserRequest updateRequest = new UserRequest(
                "John Updated",
                "existing@example.com",
                "password123"
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUser(1L, updateRequest)
        );
        assertEquals("Email already exists: existing@example.com", exception.getMessage());
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).existsByEmail("existing@example.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void updateUser_WhenUserDoesNotExist_ShouldThrowException() {
        // Given
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateUser(999L, testUserRequest)
        );
        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userRepository, times(1)).findById(999L);
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void deleteUser_WhenUserExists_ShouldDeleteUser() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        doNothing().when(userRepository).deleteById(1L);

        // When
        userService.deleteUser(1L);

        // Then
        verify(userRepository, times(1)).existsById(1L);
        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteUser_WhenUserDoesNotExist_ShouldThrowException() {
        // Given
        when(userRepository.existsById(anyLong())).thenReturn(false);

        // When & Then
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.deleteUser(999L)
        );
        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userRepository, times(1)).existsById(999L);
        verify(userRepository, never()).deleteById(anyLong());
    }
}
