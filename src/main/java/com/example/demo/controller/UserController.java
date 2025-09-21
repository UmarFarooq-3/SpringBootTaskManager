package com.example.demo.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.demo.config.JwtTokenProvider;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    public UserController(UserService userService, JwtTokenProvider jwtTokenProvider) {
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

private static final Logger logger = LoggerFactory.getLogger(UserController.class);


@GetMapping("/email")
public ResponseEntity<String> getUserEmail(@RequestHeader("Authorization") String authHeader) {
    System.out.println("Auth Header: " + authHeader);

    if (authHeader != null && authHeader.startsWith("Bearer ")) {
        String token = authHeader.substring(7);
        System.out.println("Extracted Token: " + token); 

        String email = jwtTokenProvider.extractEmail(token); 
        System.out.println("Extracted Email: " + email); 

        if (email != null) {
            return ResponseEntity.ok(email);
        }
    }
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
}

@GetMapping("/user-id")
public ResponseEntity<Long> getUserId(@RequestHeader("Authorization") String authHeader) {
    System.out.println("Auth Header: " + authHeader);

    if (authHeader != null && authHeader.startsWith("Bearer ")) {
        String token = authHeader.substring(7);
        System.out.println("Extracted Token: " + token); 

        Long userId = jwtTokenProvider.extractUserId(token); 
        System.out.println("Extracted User ID: " + userId); 

        if (userId != null) {
            return ResponseEntity.ok(userId);
        }
    }
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
}


@PostMapping("/signup")
public ResponseEntity<Map<String, String>> register(@RequestBody RegisterRequest request) {
    try {
        String email = userService.registerUser(request);
        Long userId = userService.getUserIdByEmail(email); 
        String token = jwtTokenProvider.generateToken(email, userId); 

        return ResponseEntity.ok(Map.of(
                "message", "User registered successfully",
                "token", token
        ));
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}

@PostMapping("/login")
public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request) {
    try {
        String email = userService.authenticateUser(request);
        
        Long userId = userService.getUserIdByEmail(email); 
        String token = jwtTokenProvider.generateToken(email, userId); 

        return ResponseEntity.ok(Map.of(
                "message", "Login successful",
                "token", token,
                
                "userId", userId.toString()
        ));
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}


}