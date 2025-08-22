package com.example.finance.Manager.controller;

import com.example.finance.Manager.model.User;
import com.example.finance.Manager.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        userService.register(user);
        return "User registered successfully";
    }

    @PostMapping("/login")
    public String login(@RequestBody User user, HttpSession session) {
        User validUser = userService.authenticate(user.getEmail(), user.getPassword());
        if (validUser != null) {
            session.setAttribute("user", validUser);
//            session.setAttribute("user", user);
            return "Login successful";
        } else {
            return "Invalid credentials";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "Logged out successfully";
    }

    @GetMapping("/me")
    public User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }
}