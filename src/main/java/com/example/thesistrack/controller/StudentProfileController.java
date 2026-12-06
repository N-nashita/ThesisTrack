package com.example.thesistrack.controller;

import com.example.thesistrack.service.AccountService;
import com.example.thesistrack.service.StudentProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller
@RequestMapping("/student/profile")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class StudentProfileController {

    private final StudentProfileService profileService;
    private final AccountService accountService;

    @GetMapping
    public String profile(Principal me, Model model) {
        model.addAttribute("profile", profileService.view(me.getName()));
        return "student/profile";
    }

    @PostMapping
    public String update(Principal me, @RequestParam String name,
                         @RequestParam(required = false) String researchInterest, RedirectAttributes ra) {
        return Flash.run(ra, "Profile updated", "/student/profile",
                () -> profileService.update(me.getName(), name, researchInterest));
    }

    @PostMapping("/password")
    public String changePassword(Principal me, @RequestParam String currentPassword,
                                 @RequestParam String newPassword, @RequestParam String confirmPassword,
                                 RedirectAttributes ra) {
        return Flash.run(ra, "Password changed", "/student/profile",
                () -> accountService.changePassword(me.getName(), currentPassword, newPassword, confirmPassword));
    }
}