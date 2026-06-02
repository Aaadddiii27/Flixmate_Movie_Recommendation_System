package com.example.movies.controller;

import com.example.movies.service.UserService;
import com.example.movies.dto.RegisterRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest req) {
        boolean success = userService.registerUser(
                req.getUsername(),
                req.getEmail(),
                req.getPassword()
        );

        if (success) {
            return ResponseEntity
                    .status(201)
                    .body("User registered successfully");
        } else {
            return ResponseEntity
                    .badRequest()
                    .body("Username already exists");
        }
    }
}
