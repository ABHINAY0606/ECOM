package com.manage.controller;
import com.manage.model.User;
import com.manage.dto.UserDTO; // Import your new DTO
import com.manage.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired
    private UserRepository userRepository;
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User newUser) {
        // Basic check to see if username already exists
        if (userRepository.findByUsername(newUser.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Error: Username is already taken!");
        }

        // Save the new user to MySQL
        User savedUser = userRepository.save(newUser);

        // Return the DTO (so we don't send the password back)
        UserDTO response = new UserDTO(
            savedUser.getUser_id(),
            savedUser.getUsername(),
            savedUser.getEmail(),
            savedUser.getRole()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        Optional<User> userOpt = userRepository.findByUsername(loginRequest.getUsername());

        if (userOpt.isPresent() && userOpt.get().getPassword().equals(loginRequest.getPassword())) {
            User user = userOpt.get();
            
            // Map Entity to DTO (Hiding the password)
            UserDTO response = new UserDTO(
                user.getUser_id(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
            );

            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(401).body("Invalid username or password");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        return ResponseEntity.ok("Logged out successfully");
    }
}