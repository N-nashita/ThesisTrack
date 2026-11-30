package com.example.thesistrack.service;

import com.example.thesistrack.dto.RegisterRequest;
import com.example.thesistrack.exception.DuplicateEmailException;
import com.example.thesistrack.factory.UserFactory;
import com.example.thesistrack.model.Role;
import com.example.thesistrack.model.User;
import com.example.thesistrack.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock UserRepository userRepository;
    @Mock UserFactory userFactory;
    @InjectMocks UserServiceImpl service;

    @Test
    void register_savesNewUser() {
        RegisterRequest req = new RegisterRequest("Rahim", "Rahim@Mail.com", "secret1", Role.STUDENT);
        User user = User.builder().name("Rahim").email("rahim@mail.com").role(Role.STUDENT).build();
        when(userRepository.existsByEmail("rahim@mail.com")).thenReturn(false);
        when(userFactory.create("Rahim", "rahim@mail.com", "secret1", Role.STUDENT)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);

        assertSame(user, service.register(req));
    }

    @Test
    void register_duplicateEmail_throws() {
        when(userRepository.existsByEmail("a@b.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> service.register(new RegisterRequest("A", "a@b.com", "secret1", Role.STUDENT)));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_trimsAndLowercasesEmailBeforeCheck() {
        when(userRepository.existsByEmail("a@b.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> service.register(new RegisterRequest("A", "  A@B.COM ", "secret1", Role.STUDENT)));
        verify(userRepository).existsByEmail("a@b.com");
    }
}