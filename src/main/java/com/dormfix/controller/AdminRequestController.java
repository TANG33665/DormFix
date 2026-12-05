package com.dormfix.controller;

import com.dormfix.service.AssignmentService;
import com.dormfix.service.RepairRequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class AdminRequestController {

    private final RepairRequestService requests;
    private final AssignmentService assignments;

    public AdminRequestController(RepairRequestService requests,
                                  AssignmentService assignments) {
        this.requests = requests;
        this.assignments = assignments;
    }

    @GetMapping("/admin/requests")
    public String pendingRequests(Model model) {
        model.addAttribute("requests", requests.findPendingForAdmin());
        model.addAttribute("staffOptions", assignments.findAvailableStaff());
        return "admin-requests";
    }

    @PostMapping("/admin/requests/{id}/assign")
    public String assign(@PathVariable("id") long id,
                         @RequestParam("staffId") long staffId,
                         Principal admin,
                         RedirectAttributes redirect) {
        try {
            assignments.assign(id, staffId, admin.getName());
            redirect.addFlashAttribute("assignedRequestId", id);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/requests";
    }
}