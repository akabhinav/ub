package com.uber.user.service;

import com.uber.user.dto.UpdateProfileRequest;
import com.uber.user.dto.UserProfileDTO;
import com.uber.user.exception.DuplicateUserException;
import com.uber.user.exception.UserNotFoundException;
import com.uber.user.model.Address;
import com.uber.user.model.User;
import com.uber.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService
 *
 * @author Uber Platform Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private Address testAddress;

    @BeforeEach
    void setUp() {
        testAddress = Address.builder()
                .street("123 Main St")
                .city("New York")
                .state("NY")
                .country("USA")
                .postalCode("10001")
                .build();

        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .phone("+11234567890")
                .fullName("Test User")
                .profilePicture("https://example.com/profile.jpg")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .address(testAddress)
                .preferredLanguage("en")
                .preferredPaymentMethod("credit_card")
                .rating(4.5)
                .totalRides(10)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void getUserById_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Act
        User result = userService.getUserById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getId(), result.getId());
        assertEquals(testUser.getEmail(), result.getEmail());
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getUserById_NotFound() {
        // Arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> userService.getUserById(999L));
        verify(userRepository, times(1)).findById(999L);
    }

    @Test
    void getUserById_InvalidId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.getUserById(null));
        assertThrows(IllegalArgumentException.class, () -> userService.getUserById(0L));
        assertThrows(IllegalArgumentException.class, () -> userService.getUserById(-1L));
        verify(userRepository, never()).findById(any());
    }

    @Test
    void getProfileByUserId_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Act
        UserProfileDTO result = userService.getProfileByUserId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getId(), result.getId());
        assertEquals(testUser.getEmail(), result.getEmail());
        assertEquals(testUser.getFullName(), result.getFullName());
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void updateProfile_Success() {
        // Arrange
        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .fullName("Updated Name")
                .phone("+19876543210")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByPhone("+19876543210")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        UserProfileDTO result = userService.updateProfile(1L, request);

        // Assert
        assertNotNull(result);
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).existsByPhone("+19876543210");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void updateProfile_DuplicateEmail() {
        // Arrange
        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .email("duplicate@example.com")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("duplicate@example.com")).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateUserException.class, () -> userService.updateProfile(1L, request));
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).existsByEmail("duplicate@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateProfile_DuplicatePhone() {
        // Arrange
        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .phone("+19999999999")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByPhone("+19999999999")).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateUserException.class, () -> userService.updateProfile(1L, request));
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).existsByPhone("+19999999999");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateProfile_NoUpdates() {
        // Arrange
        UpdateProfileRequest request = new UpdateProfileRequest();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.updateProfile(1L, request));
        verify(userRepository, never()).findById(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void searchUsers_Success() {
        // Arrange
        List<User> users = Arrays.asList(testUser);
        when(userRepository.searchUsers("test")).thenReturn(users);

        // Act
        List<UserProfileDTO> result = userService.searchUsers("test");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUser.getEmail(), result.get(0).getEmail());
        verify(userRepository, times(1)).searchUsers("test");
    }

    @Test
    void searchUsers_EmptyTerm() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.searchUsers(""));
        assertThrows(IllegalArgumentException.class, () -> userService.searchUsers(null));
        assertThrows(IllegalArgumentException.class, () -> userService.searchUsers("   "));
        verify(userRepository, never()).searchUsers(any());
    }

    @Test
    void findByEmail_Success() {
        // Arrange
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        // Act
        UserProfileDTO result = userService.findByEmail("test@example.com");

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getEmail(), result.getEmail());
        verify(userRepository, times(1)).findByEmail("test@example.com");
    }

    @Test
    void findByEmail_NotFound() {
        // Arrange
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> userService.findByEmail("notfound@example.com"));
        verify(userRepository, times(1)).findByEmail("notfound@example.com");
    }

    @Test
    void findByPhone_Success() {
        // Arrange
        when(userRepository.findByPhone("+11234567890")).thenReturn(Optional.of(testUser));

        // Act
        UserProfileDTO result = userService.findByPhone("+11234567890");

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getPhone(), result.getPhone());
        verify(userRepository, times(1)).findByPhone("+11234567890");
    }

    @Test
    void incrementTotalRides_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        int initialRides = testUser.getTotalRides();

        // Act
        userService.incrementTotalRides(1L);

        // Assert
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void updateRating_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        userService.updateRating(1L, 5.0);

        // Assert
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void updateRating_InvalidRating() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.updateRating(1L, -1.0));
        assertThrows(IllegalArgumentException.class, () -> userService.updateRating(1L, 6.0));
        assertThrows(IllegalArgumentException.class, () -> userService.updateRating(1L, null));
        verify(userRepository, never()).findById(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void getTopRatedUsers_Success() {
        // Arrange
        List<User> users = Arrays.asList(testUser);
        when(userRepository.findTopRatedUsers(4.5)).thenReturn(users);

        // Act
        List<UserProfileDTO> result = userService.getTopRatedUsers(4.5);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getRating() >= 4.5);
        verify(userRepository, times(1)).findTopRatedUsers(4.5);
    }

    @Test
    void getTopRatedUsers_InvalidMinRating() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.getTopRatedUsers(-1.0));
        assertThrows(IllegalArgumentException.class, () -> userService.getTopRatedUsers(6.0));
        assertThrows(IllegalArgumentException.class, () -> userService.getTopRatedUsers(null));
        verify(userRepository, never()).findTopRatedUsers(any());
    }

    @Test
    void getAllUsers_Success() {
        // Arrange
        List<User> users = Arrays.asList(testUser);
        when(userRepository.findAll()).thenReturn(users);

        // Act
        List<UserProfileDTO> result = userService.getAllUsers();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userRepository, times(1)).findAll();
    }
}
