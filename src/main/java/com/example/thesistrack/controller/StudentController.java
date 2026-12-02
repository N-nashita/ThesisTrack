package com.example.thesistrack.controller;

import com.example.thesistrack.service.StudentService;
import com.example.thesistrack.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final SubmissionService submissionService;

    @GetMapping("/dashboard")
    public String dashboard(Principal me, Model model) {
        model.addAttribute("view", studentService.dashboard(me.getName()));
        return "student/dashboard";
    }

    @PostMapping("/milestones/{id}/submit")
    public String submit(@PathVariable Long id, @RequestParam("file") MultipartFile file,
                         Principal me, RedirectAttributes ra) {
        return Flash.run(ra, "Report submitted", "/student/dashboard",
                () -> submissionService.submit(id, me.getName(), file));
    }
}