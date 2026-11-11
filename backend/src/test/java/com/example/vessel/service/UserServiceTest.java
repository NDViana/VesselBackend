package com.example.vessel.service;

import com.example.vessel.entity.UserEntity;
import com.example.vessel.entity.enums.Role;
import com.example.vessel.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final String EMAIL = "test@example.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void findByEmail_returnsNormalizedMatch() {
        UserEntity user = user();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        Optional<UserEntity> result = userService.findByEmail("  TEST@example.com  ");

        assertThat(result).containsSame(user);
        verify(userRepository).findByEmail(EMAIL);
        verifyNoMoreInteractions(userRepository, passwordEncoder);
    }

    @Test
    void createUser_savesNormalizedUser() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-secret");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserEntity result = userService.createUser("  Test User  ", "  TEST@example.com  ", "secret123");

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(captor.capture());
        UserEntity saved = captor.getValue();

        assertThat(saved.getName()).isEqualTo("Test User");
        assertThat(saved.getEmail()).isEqualTo(EMAIL);
        assertThat(saved.getRole()).isEqualTo(Role.USER);
        assertThat(saved.getEncodedPassword()).isEqualTo("encoded-secret");
        assertThat(result).isSameAs(saved);
        verify(userRepository).findByEmail(EMAIL);
        verify(passwordEncoder).encode("secret123");
        verifyNoMoreInteractions(userRepository, passwordEncoder);
    }

    @Test
    void createUser_throwsWhenEmailAlreadyExists() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user()));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.createUser("Test User", EMAIL, "secret123"));

        assertThat(exception).hasMessage("email already exists");
        verify(userRepository).findByEmail(EMAIL);
        verifyNoInteractions(passwordEncoder);
        verifyNoMoreInteractions(userRepository);
    }

    private static UserEntity user() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail(EMAIL);
        user.setEncodedPassword("secret");
        user.setRole(Role.USER);
        return user;
    }
}
