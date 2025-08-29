package com.parkapp.service;

import com.parkapp.dto.UserDto;
import com.parkapp.entity.User;
import com.parkapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private UserDto testUserDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setName("John Doe");
        testUser.setEmail("john@example.com");
        testUser.setPhone("123456789");
        testUser.setUserType(User.UserType.USER);
        testUser.setIsActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());

        testUserDto = new UserDto(testUser);
    }

    @Test
    void testGetAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(testUser));

        List<UserDto> result = userService.getAllUsers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUser.getEmail(), result.get(0).getEmail());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void testGetUserById_Success() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));

        Optional<UserDto> result = userService.getUserById(testUser.getId());

        assertTrue(result.isPresent());
        assertEquals(testUser.getEmail(), result.get().getEmail());
    }

    @Test
    void testGetUserById_NotFound() {
        UUID nonExistentId = UUID.randomUUID();
        when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        Optional<UserDto> result = userService.getUserById(nonExistentId);

        assertTrue(result.isEmpty());
    }

    @Test
    void testCreateUser() {
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserDto result = userService.createUser(testUserDto);

        assertNotNull(result);
        assertEquals(testUser.getEmail(), result.getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testUpdateUser_Success() {
        UserDto updateDto = new UserDto();
        updateDto.setName("Jane Doe");
        updateDto.setEmail("jane@example.com");
        updateDto.setPhone("987654321");
        updateDto.setUserType(User.UserType.OWNER);
        updateDto.setIsActive(true);

        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<UserDto> result = userService.updateUser(testUser.getId(), updateDto);

        assertTrue(result.isPresent());
        assertEquals("Jane Doe", result.get().getName());
        assertEquals("jane@example.com", result.get().getEmail());
        assertEquals("987654321", result.get().getPhone());
        assertEquals(User.UserType.OWNER, result.get().getUserType());
    }

    @Test
    void testUpdateUser_NotFound() {
        UUID nonExistentId = UUID.randomUUID();
        when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        Optional<UserDto> result = userService.updateUser(nonExistentId, testUserDto);

        assertTrue(result.isEmpty());
    }

    @Test
    void testDeleteUser_Success() {
        UUID userId = testUser.getId();

        when(userRepository.existsById(userId)).thenReturn(true);

        boolean deleted = userService.deleteUser(userId);

        assertTrue(deleted);
        verify(userRepository, times(1)).existsById(userId);
        verify(userRepository, times(1)).deleteById(userId);
        verify(userRepository, never()).delete(any()); // opcional, asegura que no se llama a delete(entity)
    }

    @Test
    void testDeleteUser_NotFound() {
        UUID userId = testUser.getId();

        when(userRepository.existsById(userId)).thenReturn(false);

        boolean deleted = userService.deleteUser(userId);

        assertFalse(deleted);
        verify(userRepository, times(1)).existsById(userId);
        verify(userRepository, never()).deleteById(any());
    }


    @Test
    void testGetUserByEmail_Success() {
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));

        Optional<UserDto> result = userService.getUserByEmail(testUser.getEmail());

        assertTrue(result.isPresent());
        assertEquals(testUser.getEmail(), result.get().getEmail());
    }

    @Test
    void testGetUserByEmail_NotFound() {
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        Optional<UserDto> result = userService.getUserByEmail("notfound@example.com");

        assertTrue(result.isEmpty());
    }
}
