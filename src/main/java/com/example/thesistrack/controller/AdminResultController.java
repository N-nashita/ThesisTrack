package com.example.thesistrack.controller;

import com.example.thesistrack.service.ResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/results")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminResultController {

    private final ResultService resultService;

    @GetMapping
    public String results(Model model) {
        model.addAttribute("results", resultService.all());
        return "admin/results";
    }

    @PostMapping("/{thesisId}/generate")
    public String generate(@PathVariable Long thesisId, RedirectAttributes ra) {
        return Flash.run(ra, "Final result generated and published to the student", "/admin/results",
                () -> resultService.generate(thesisId));
    }
}