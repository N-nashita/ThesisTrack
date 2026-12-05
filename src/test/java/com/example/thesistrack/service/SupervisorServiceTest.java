package com.example.thesistrack.service;

import com.example.thesistrack.exception.BusinessRuleException;
import com.example.thesistrack.model.*;
import com.example.thesistrack.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupervisorServiceTest {

    @Mock ThesisRepository thesisRepository;
    @Mock MeetingRepository meetingRepository;
    @Mock MilestoneRepository milestoneRepository;
    @Mock SubmissionRepository submissionRepository;
    @Mock EvaluationRepository evaluationRepository;
    @InjectMocks SupervisorService service;

    private Thesis thesis() {
        User sup = User.builder().id(2L).email("t@x.com").role(Role.SUPERVISOR).build();
        return Thesis.builder().id(1L).supervisor(sup).build();
    }

    @Test
    void saveMeeting_createsNewMeeting() {
        Thesis t = thesis();
        when(thesisRepository.findById(1L)).thenReturn(Optional.of(t));
        when(meetingRepository.findByThesisId(1L)).thenReturn(Optional.empty());

        service.saveMeeting(1L, "t@x.com", LocalDate.of(2027, 1, 10), LocalTime.of(10, 30));

        ArgumentCaptor<Meeting> captor = ArgumentCaptor.forClass(Meeting.class);
        verify(meetingRepository).save(captor.capture());
        assertEquals(LocalTime.of(10, 30), captor.getValue().getMeetingTime());
    }

    @Test
    void ownThesis_ofAnotherSupervisor_isDenied() {
        when(thesisRepository.findById(1L)).thenReturn(Optional.of(thesis()));

        assertThrows(AccessDeniedException.class, () -> service.ownThesis(1L, "other@x.com"));
    }

    @Test
    void addMilestone_blankTitle_isRejected() {
        when(thesisRepository.findById(1L)).thenReturn(Optional.of(thesis()));

        assertThrows(BusinessRuleException.class,
                () -> service.addMilestone(1L, "t@x.com", " ", "d", LocalDate.now(), 20));
        verify(milestoneRepository, never()).save(any());
    }

    @Test
    void addMilestone_validInput_isSaved() {
        when(thesisRepository.findById(1L)).thenReturn(Optional.of(thesis()));

        service.addMilestone(1L, "t@x.com", "Literature Review", "d", LocalDate.of(2027, 2, 1), 20);

        verify(milestoneRepository).save(any(Milestone.class));
    }

    @Test
    void updateMilestone_maxMarksLowerThanGivenMarks_isRejected() {
        Thesis t = thesis();
        Milestone m = Milestone.builder().id(10L).thesis(t).title("M").deadline(LocalDate.now()).totalMarks(20).build();
        Evaluation given = Evaluation.builder().marks(18).build();
        when(milestoneRepository.findById(10L)).thenReturn(Optional.of(m));
        when(thesisRepository.findById(1L)).thenReturn(Optional.of(t));
        when(evaluationRepository.findBySubmissionMilestoneId(10L)).thenReturn(List.of(given));

        assertThrows(BusinessRuleException.class,
                () -> service.updateMilestone(10L, "t@x.com", "M", "d", LocalDate.now(), 10));
    }
}