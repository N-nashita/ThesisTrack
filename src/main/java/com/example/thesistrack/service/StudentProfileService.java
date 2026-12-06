package com.example.thesistrack.service;

import com.example.thesistrack.model.StudentProfile;
import com.example.thesistrack.model.User;
import com.example.thesistrack.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentProfileService {

    private final StudentProfileRepository profileRepository;
    private final AccountService accountService;

    public record ProfileView(String name, String email, String researchInterest) {}

    public ProfileView view(String email) {
        User user = accountService.find(email);
        String interest = profileRepository.findByUserId(user.getId())
                .map(StudentProfile::getResearchInterest).orElse("");
        return new ProfileView(user.getName(), user.getEmail(), interest == null ? "" : interest);
    }

    @Transactional
    public void update(String email, String name, String researchInterest) {
        accountService.updateName(email, name);
        User user = accountService.find(email);
        StudentProfile profile = profileRepository.findByUserId(user.getId())
                .orElseGet(() -> StudentProfile.builder().user(user).build());
        profile.setResearchInterest(researchInterest == null ? "" : researchInterest.trim());
        profileRepository.save(profile);
    }
}