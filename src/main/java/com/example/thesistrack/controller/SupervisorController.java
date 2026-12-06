package com.example.thesistrack.controller;

import com.example.thesistrack.model.Remark;
import com.example.thesistrack.service.ReviewService;
import com.example.thesistrack.service.SupervisorService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/supervisor")
@PreAuthorize("hasRole('SUPERVISOR')")
@RequiredArgsConstructor
public class SupervisorController {

    private final SupervisorService supervisorService;
    private final ReviewService reviewService;

    @GetMapping("/dashboard")
    public String dashboard(Principal me, Model model) {
        model.addAttribute("advisees", supervisorService.advisees(me.getName()));
        return "supervisor/dashboard";
    }

    @GetMapping("/thesis/{id}")
    public String thesis(@PathVariable Long id, Principal me, Model model) {
        model.addAttribute("view", supervisorService.thesisView(id, me.getName()));
        return "supervisor/thesis";
    }

    @PostMapping("/thesis/{id}/meeting")
    public String meeting(@PathVariable Long id, Principal me,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time,
                          RedirectAttributes ra) {
        return Flash.run(ra, "Meeting saved", "/supervisor/thesis/" + id,
                () -> supervisorService.saveMeeting(id, me.getName(), date, time));
    }

    @PostMapping("/thesis/{id}/milestones")
    public String addMilestone(@PathVariable Long id, Principal me, @RequestParam String title,
                               @RequestParam(required = false) String description,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadline,
                               @RequestParam int totalMarks, RedirectAttributes ra) {
        return Flash.run(ra, "Milestone created", "/supervisor/thesis/" + id,
                () -> supervisorService.addMilestone(id, me.getName(), title, description, deadline, totalMarks));
    }

    @PostMapping("/milestones/{milestoneId}/update")
    public String updateMilestone(@PathVariable Long milestoneId, @RequestParam Long thesisId, Principal me,
                                  @RequestParam String title, @RequestParam(required = false) String description,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadline,
                                  @RequestParam int totalMarks, RedirectAttributes ra) {
        return Flash.run(ra, "Milestone updated", "/supervisor/thesis/" + thesisId,
                () -> supervisorService.updateMilestone(milestoneId, me.getName(), title, description, deadline, totalMarks));
    }

    @PostMapping("/thesis/{id}/title")
    public String updateTitle(@PathVariable Long id, Principal me, @RequestParam String title,
                              RedirectAttributes ra) {
        return Flash.run(ra, "Thesis title updated", "/supervisor/dashboard",
                () -> supervisorService.updateTitle(id, me.getName(), title));
    }

    @GetMapping("/submissions/{id}")
    public String reviewPage(@PathVariable Long id, Principal me, Model model) {
        model.addAttribute("view", reviewService.reviewView(id, me.getName()));
        model.addAttribute("remarks", Remark.values());
        return "supervisor/review";
    }

    @PostMapping("/submissions/{id}/review")
    public String review(@PathVariable Long id, @RequestParam Long thesisId, Principal me,
                         @RequestParam Remark remark, @RequestParam(required = false) String comments,
                         @RequestParam(required = false) Integer marks, @RequestParam String decision,
                         RedirectAttributes ra) {
        return Flash.run(ra, "Review saved", "/supervisor/thesis/" + thesisId,
                () -> reviewService.review(id, me.getName(), remark, comments, marks, "APPROVE".equals(decision)));
    }
}