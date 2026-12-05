package com.dormfix.controller;

import com.dormfix.repository.IssueCategoryRepository;
import com.dormfix.service.RepairRequestService;
import com.dormfix.service.StudentConfirmationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class StudentRequestController {

    private final IssueCategoryRepository categories;
    private final RepairRequestService requests;
    private final StudentConfirmationService confirmations;

    public StudentRequestController(IssueCategoryRepository categories,
                                    RepairRequestService requests,
                                    StudentConfirmationService confirmations) {
        this.categories = categories;
        this.requests = requests;
        this.confirmations = confirmations;
    }

    @GetMapping("/student/requests")
    public String myRequests(Principal student, Model model) {
        model.addAttribute("requests", requests.findForStudent(student.getName()));
        return "my-requests";
    }

    @GetMapping("/student/requests/new")
    public String newRequest(Model model) {
        model.addAttribute("categories", categories.findByActiveTrueOrderByNameAsc());
        return "new-request";
    }

    @PostMapping("/student/requests")
    public String submit(Principal student,
                         @RequestParam(name = "categoryId", required = false) Long categoryId,
                         @RequestParam(name = "description", defaultValue = "") String description,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            if (categoryId == null) {
                throw new IllegalArgumentException("Choose an issue category.");
            }
            long requestId = requests.submit(student.getName(), categoryId, description);
            redirect.addFlashAttribute("requestId", requestId);
            return "redirect:/student/requests/new";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("selectedCategoryId", categoryId);
            model.addAttribute("description", description);
            return newRequest(model);
        }
    }

    @PostMapping("/student/requests/{id}/confirm")
    public String confirm(@PathVariable("id") long id, Principal student,
                          RedirectAttributes redirect) {
        try {
            confirmations.confirm(id, student.getName());
            redirect.addFlashAttribute("message", "Request #" + id + " is closed.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/requests";
    }

    @PostMapping("/student/requests/{id}/feedback")
    public String rateRepair(@PathVariable("id") long id,
                             @RequestParam(name = "rating", defaultValue = "0") int rating,
                             @RequestParam(name = "comment", defaultValue = "") String comment,
                             Principal student, RedirectAttributes redirect) {
        try {
            confirmations.rateRepair(id, student.getName(), rating, comment);
            redirect.addFlashAttribute("message", "Rating saved for request #" + id + ".");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/requests";
    }

    @PostMapping("/student/requests/{id}/return")
    public String returnRequest(@PathVariable("id") long id,
                                @RequestParam("version") long version,
                                @RequestParam(name = "reason", defaultValue = "") String reason,
                                Principal student, RedirectAttributes redirect) {
        try {
            confirmations.returnForReassignment(id, version, student.getName(), reason);
            redirect.addFlashAttribute("message", "Request #" + id + " was returned for reassignment.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/requests";
    }
}
