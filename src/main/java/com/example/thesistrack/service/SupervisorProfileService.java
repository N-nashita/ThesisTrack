package com.example.thesistrack.service;

import com.example.thesistrack.exception.BusinessRuleException;
import com.example.thesistrack.exception.ResourceNotFoundException;
import com.example.thesistrack.model.SupervisorProfile;
import com.example.thesistrack.model.User;
import com.example.thesistrack.repository.SupervisorProfileRepository;
import com.example.thesistrack.repository.ThesisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupervisorProfileService {

    private final SupervisorProfileRepository profileRepository;
    private final ThesisRepository thesisRepository;
    private final AccountService accountService;

    public record ProfileView(String name, String email, String researchInterest,
                              int maxStudents, long assigned) {}

    public ProfileView view(String email) {
        User user = accountService.find(email);
        SupervisorProfile profile = profileOf(user);
        return new ProfileView(user.getName(), user.getEmail(), profile.getResearchInterest(),
                profile.getMaxStudents(), thesisRepository.countBySupervisorId(user.getId()));
    }

    @Transactional
    public void update(String email, String name, String researchInterest) {
        if (researchInterest == null || researchInterest.isBlank()) {
            throw new BusinessRuleException("Research interest is required");
        }
        accountService.updateName(email, name);
        SupervisorProfile profile = profileOf(accountService.find(email));
        profile.setResearchInterest(researchInterest.trim());
        profileRepository.save(profile);
    }

    private SupervisorProfile profileOf(User user) {
        return profileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor profile not found"));
    }
}