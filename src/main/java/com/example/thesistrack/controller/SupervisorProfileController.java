package com.example.thesistrack.controller;

import com.example.thesistrack.service.AccountService;
import com.example.thesistrack.service.SupervisorProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller
@RequestMapping("/supervisor/profile")
@PreAuthorize("hasRole('SUPERVISOR')")
@RequiredArgsConstructor
public class SupervisorProfileController {

    private final SupervisorProfileService profileService;
    private final AccountService accountService;

    @GetMapping
    public String profile(Principal me, Model model) {
        model.addAttribute("profile", profileService.view(me.getName()));
        return "supervisor/profile";
    }

    @PostMapping
    public String update(Principal me, @RequestParam String name, @RequestParam String researchInterest,
                         RedirectAttributes ra) {
        return Flash.run(ra, "Profile updated", "/supervisor/profile",
                () -> profileService.update(me.getName(), name, researchInterest));
    }

    @PostMapping("/password")
    public String changePassword(Principal me, @RequestParam String currentPassword,
                                 @RequestParam String newPassword, @RequestParam String confirmPassword,
                                 RedirectAttributes ra) {
        return Flash.run(ra, "Password changed", "/supervisor/profile",
                () -> accountService.changePassword(me.getName(), currentPassword, newPassword, confirmPassword));
    }
}