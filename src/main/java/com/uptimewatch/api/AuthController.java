package com.uptimewatch.api;

import com.uptimewatch.auth.JwtService;
import com.uptimewatch.domain.User;
import com.uptimewatch.dto.LoginRequest;
import com.uptimewatch.dto.RegisterRequest;
import com.uptimewatch.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest req) {
        if (req.getEmail() == null || req.getPassword() == null) {
            return ResponseEntity.badRequest().body("email and password required");
        }

        if (userRepo.findByEmail(req.getEmail()) != null) {
            return ResponseEntity.badRequest().body("email exists");
        }

        User u = new User();
        u.setEmail(req.getEmail());
        u.setPassword(req.getPassword()); // TODO: hash password
        u.setPhone(req.getPhone());
        u.setCreatedAt(System.currentTimeMillis());
        userRepo.save(u);
        return ResponseEntity.ok("OK");
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest req) {
        if (req.getEmail() == null || req.getPassword() == null) {
            return ResponseEntity.badRequest().body("email and password required");
        }

        User user = userRepo.findByEmail(req.getEmail());
        if (user == null) return ResponseEntity.status(401).body("INVALID");

        // TODO: use hashed password comparison in production
        if (!user.getPassword().equals(req.getPassword())) {
            return ResponseEntity.status(401).body("INVALID");
        }

        String token = jwtService.generate(user.getId());
        return ResponseEntity.ok(token);
    }
}
