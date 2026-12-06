package com.example.thesistrack.service;

import com.example.thesistrack.dto.AdminViews.StudentRow;
import com.example.thesistrack.dto.AdminViews.SupervisorRow;
import com.example.thesistrack.exception.BusinessRuleException;
import com.example.thesistrack.exception.ResourceNotFoundException;
import com.example.thesistrack.model.*;
import com.example.thesistrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssignmentService {

    public static final int MAX_STUDENTS = 3;

    private final UserRepository userRepository;
    private final ThesisRepository thesisRepository;
    private final SupervisorProfileRepository supervisorProfileRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final MeetingRepository meetingRepository;
    private final MilestoneRepository milestoneRepository;
    private final SubmissionRepository submissionRepository;
    private final EvaluationRepository evaluationRepository;
    private final FinalResultRepository finalResultRepository;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @Transactional
    public Thesis assign(Long studentId, Long supervisorId, String title) {
        User student = userRepository.findById(studentId)
                .filter(u -> u.getRole() == Role.STUDENT)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        User supervisor = userRepository.findById(supervisorId)
                .filter(u -> u.getRole() == Role.SUPERVISOR)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor not found: " + supervisorId));
        SupervisorProfile profile = supervisorProfileRepository.findByUserId(supervisorId)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor profile not found"));

        if (thesisRepository.existsByStudentId(studentId)) {
            throw new BusinessRuleException("This student already has a supervisor");
        }
        int capacity = Math.min(profile.getMaxStudents(), MAX_STUDENTS);
        if (thesisRepository.countBySupervisorId(supervisorId) >= capacity) {
            throw new BusinessRuleException("Supervisor capacity is full (" + capacity + " students)");
        }
        return thesisRepository.save(Thesis.builder()
                .student(student)
                .supervisor(supervisor)
                .title(title == null || title.isBlank() ? "Untitled thesis" : title.trim())
                .build());
    }

    /** Deletes the assignment and everything that belongs to it. */
    @Transactional
    public void unassign(Long thesisId) {
        Thesis thesis = thesisRepository.findById(thesisId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + thesisId));
        List<String> files = new ArrayList<>();
        for (Milestone m : milestoneRepository.findByThesisIdOrderByDeadlineAsc(thesisId)) {
            for (Submission s : submissionRepository.findByMilestoneIdOrderByVersionDesc(m.getId())) {
                evaluationRepository.findBySubmissionId(s.getId()).ifPresent(evaluationRepository::delete);
                files.add(s.getDocumentUrl());
                submissionRepository.delete(s);
            }
            milestoneRepository.delete(m);
        }
        meetingRepository.findByThesisId(thesisId).ifPresent(meetingRepository::delete);
        finalResultRepository.findByThesisId(thesisId).ifPresent(finalResultRepository::delete);
        thesisRepository.delete(thesis);
        files.forEach(this::deleteFile);
    }

    public List<Thesis> allTheses() { return thesisRepository.findAll(); }

    public List<User> unassignedStudents() {
        return userRepository.findByRole(Role.STUDENT).stream()
                .filter(s -> !thesisRepository.existsByStudentId(s.getId()))
                .toList();
    }

    public List<StudentRow> studentRows() {
        return userRepository.findByRole(Role.STUDENT).stream()
                .map(u -> new StudentRow(u.getName(), u.getEmail(),
                        studentProfileRepository.findByUserId(u.getId())
                                .map(StudentProfile::getResearchInterest).orElse("")))
                .toList();
    }

    public List<SupervisorRow> supervisorRows() {
        return supervisorProfileRepository.findAll().stream()
                .map(p -> new SupervisorRow(p.getUser().getId(), p.getUser().getName(), p.getUser().getEmail(),
                        p.getResearchInterest(), Math.min(p.getMaxStudents(), MAX_STUDENTS),
                        thesisRepository.countBySupervisorId(p.getUser().getId())))
                .toList();
    }

    private void deleteFile(String name) {
        try {
            Files.deleteIfExists(Path.of(uploadDir).toAbsolutePath().resolve(name));
        } catch (IOException ignored) {
            // the database rows are already gone; a leftover file is harmless
        }
    }
}