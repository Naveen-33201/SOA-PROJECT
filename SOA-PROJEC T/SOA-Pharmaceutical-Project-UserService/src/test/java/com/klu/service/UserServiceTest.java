
package com.klu.service;

import com.klu.entity.User;
import com.klu.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    // Helper method to create sample user
    private User createUser() {

        User user = new User();

        user.setId(1L);
        user.setName("Naveen");
        user.setEmail("naveen@gmail.com");
        user.setPassword("123456");
        user.setRole("CUSTOMER");

        return user;
    }

    // 1. Test user registration
    @Test
    void testRegisterUser() {

        User user = createUser();

        when(userRepository.save(user)).thenReturn(user);

        User result = userService.registerUser(user);

        assertNotNull(result);
        assertEquals("Naveen", result.getName());
        assertEquals("CUSTOMER", result.getRole());

        verify(userRepository).save(user);
    }

    // 2. Test getting all users
    @Test
    void testGetAllUsers() {

        List<User> users = Arrays.asList(
                createUser(),
                createUser()
        );

        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());

        verify(userRepository).findAll();
    }

    // 3. Test getting user by ID
    @Test
    void testGetUserById() {

        User user = createUser();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        User result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals("Naveen", result.getName());
        assertEquals("naveen@gmail.com", result.getEmail());
    }

    // 4. Test user not found by ID
    @Test
    void testGetUserByIdNotFound() {

        when(userRepository.findById(10L))
                .thenReturn(Optional.empty());

        User result = userService.getUserById(10L);

        assertNull(result);
    }

    // 5. Test getting user by email
    @Test
    void testGetUserByEmail() {

        User user = createUser();

        when(userRepository.findByEmail("naveen@gmail.com"))
                .thenReturn(user);

        User result =
                userService.getUserByEmail("naveen@gmail.com");

        assertNotNull(result);
        assertEquals("Naveen", result.getName());

        verify(userRepository).findByEmail("naveen@gmail.com");
    }

    // 6. Test updating user role
    @Test
    void testUpdateUserRole() {

        User user = createUser();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.save(user)).thenReturn(user);

        User result =
                userService.updateUserRole(1L, "PHARMACY");

        assertEquals("PHARMACY", result.getRole());

        verify(userRepository).save(user);
    }

    // 7. Test invalid role
    @Test
    void testUpdateUserInvalidRole() {

        User user = createUser();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        assertThrows(IllegalArgumentException.class,
                () -> userService.updateUserRole(1L, "ADMIN"));

        verify(userRepository, never()).save(any());
    }

    // 8. Test updating role for nonexistent user
    @Test
    void testUpdateRoleUserNotFound() {

        when(userRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> userService.updateUserRole(10L, "PHARMACY"));

        verify(userRepository, never()).save(any());
    }
}
