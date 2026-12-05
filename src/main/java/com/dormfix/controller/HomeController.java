package com.dormfix.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/student/dashboard")
    public String studentDashboard(Principal principal, Model model) {
        model.addAttribute("studentUsername", principal.getName());
        return "index";
    }
}
