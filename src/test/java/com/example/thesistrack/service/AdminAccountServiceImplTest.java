package com.example.thesistrack.service;

import com.example.thesistrack.dto.*;
import com.example.thesistrack.exception.ResourceNotFoundException;
import com.example.thesistrack.model.*;
import com.example.thesistrack.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminAccountServiceImplTest {

    @Mock UserService userService;
    @Mock UserRepository userRepository;
    @Mock SupervisorProfileRepository supervisorProfileRepository;
    @InjectMocks AdminAccountServiceImpl service;

    private User user(long id, Role role) {
        return User.builder().id(id).name("N" + id).email("n" + id + "@x.com").role(role).build();
    }

    @Test
    void createStudent_registersWithStudentRole() {
        when(userService.register(any())).thenReturn(user(1, Role.STUDENT));

        UserResponse res = service.createStudent(new CreateStudentRequest("N1", "n1@x.com", "secret1"));

        ArgumentCaptor<RegisterRequest> captor = ArgumentCaptor.forClass(RegisterRequest.class);
        verify(userService).register(captor.capture());
        assertEquals(Role.STUDENT, captor.getValue().role());
        assertEquals(Role.STUDENT, res.role());
    }

    @Test
    void createSupervisor_savesProfileWithTrimmedInterest() {
        when(userService.register(any())).thenReturn(user(2, Role.SUPERVISOR));
        when(supervisorProfileRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SupervisorResponse res = service.createSupervisor(
                new CreateSupervisorRequest("N2", "n2@x.com", "secret1", "  AI  ", 2));

        assertEquals("AI", res.researchInterest());
        assertEquals(2, res.maxStudents());
    }

    @Test
    void getStudent_notFound_throws() {
        when(userRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getStudent(5L));
    }

    @Test
    void getAllStudents_returnsOnlyStudentRole() {
        when(userRepository.findByRole(Role.STUDENT)).thenReturn(List.of(user(1, Role.STUDENT)));

        assertEquals(1, service.getAllStudents().size());
    }
}