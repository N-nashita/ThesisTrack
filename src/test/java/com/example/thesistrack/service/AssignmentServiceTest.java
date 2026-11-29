package com.example.thesistrack.service;

import com.example.thesistrack.exception.BusinessRuleException;
import com.example.thesistrack.model.*;
import com.example.thesistrack.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    @Mock UserRepository userRepository;
    @Mock ThesisRepository thesisRepository;
    @Mock SupervisorProfileRepository supervisorProfileRepository;
    @InjectMocks AssignmentService service;

    @Test
    void assign_whenSupervisorFull_throwsAndDoesNotSave() {
        User student = User.builder().id(1L).role(Role.STUDENT).build();
        User supervisor = User.builder().id(2L).role(Role.SUPERVISOR).build();
        SupervisorProfile profile = SupervisorProfile.builder().user(supervisor).maxStudents(3).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(userRepository.findById(2L)).thenReturn(Optional.of(supervisor));
        when(supervisorProfileRepository.findByUserId(2L)).thenReturn(Optional.of(profile));
        when(thesisRepository.existsByStudentId(1L)).thenReturn(false);
        when(thesisRepository.countBySupervisorId(2L)).thenReturn(3L);

        assertThrows(BusinessRuleException.class, () -> service.assign(1L, 2L, "T", "AI"));
        verify(thesisRepository, never()).save(any());
    }
}