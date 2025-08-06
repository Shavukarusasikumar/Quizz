package com.brain.quizz.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute("javax.servlet.error.status_code");
        Object message = request.getAttribute("javax.servlet.error.message");
        
        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());
            
            if (statusCode == 404) {
                model.addAttribute("errorCode", "404");
                model.addAttribute("errorMessage", "Page not found");
                model.addAttribute("errorDescription", "The page you are looking for does not exist.");
            } else {
                model.addAttribute("errorCode", statusCode);
                model.addAttribute("errorMessage", "An error occurred");
                model.addAttribute("errorDescription", message != null ? message.toString() : "Something went wrong");
            }
        } else {
            model.addAttribute("errorCode", "Unknown");
            model.addAttribute("errorMessage", "An error occurred");
            model.addAttribute("errorDescription", "Something went wrong");
        }
        
        return "error";
    }
} 