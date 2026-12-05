package com.dormfix.controller;

import com.dormfix.service.StaffRequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class StaffRequestController {

    private final StaffRequestService requests;

    public StaffRequestController(StaffRequestService requests) {
        this.requests = requests;
    }

    @GetMapping("/staff/requests")
    public String assignedRequests(Principal staff, Model model) {
        model.addAttribute("requests", requests.findAssignedTo(staff.getName()));
        return "staff-requests";
    }

    @PostMapping("/staff/requests/{id}/start")
    public String startRepair(@PathVariable("id") long id,
                              Principal staff,
                              RedirectAttributes redirect) {
        try {
            requests.startRepair(id, staff.getName());
            redirect.addFlashAttribute("message", "Repair started for request #" + id + ".");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/requests";
    }

    @PostMapping("/staff/requests/{id}/progress")
    public String addProgressNote(@PathVariable("id") long id,
                                  @RequestParam(name = "note", defaultValue = "") String note,
                                  Principal staff, RedirectAttributes redirect) {
        try {
            requests.addProgressNote(id, staff.getName(), note);
            redirect.addFlashAttribute("message", "Progress note added to request #" + id + ".");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/requests";
    }

    @PostMapping("/staff/requests/{id}/complete")
    public String completeRepair(@PathVariable("id") long id,
                                 @RequestParam(name = "result", defaultValue = "") String result,
                                 Principal staff,
                                 RedirectAttributes redirect) {
        try {
            requests.completeRepair(id, staff.getName(), result);
            redirect.addFlashAttribute("message",
                    "Request #" + id + " is awaiting student confirmation.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/requests";
    }
}