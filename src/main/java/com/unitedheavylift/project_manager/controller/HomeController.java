package com.unitedheavylift.project_manager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Displays the personal start page with the user's projects and tasks.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String showHome() {
        return "home";
    }

}
