package com.qissa.controller;

import com.qissa.dto.AuthResponse;
import com.qissa.dto.LoginRequest;
import com.qissa.dto.RegisterRequest;
import com.qissa.model.ChildProfile;
import com.qissa.model.User;
import com.qissa.service.JwtService;
import com.qissa.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        User.UserRole role;
        try {
            role = User.UserRole.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid role");
        }

        User user = new User(
                request.getEmail(),
                request.getPassword(),
                role,
                request.getFirstName(),
                request.getLastName()
        );

        User savedUser = userService.registerUser(user);

        // Используем UserDetails для генерации токена
        UserDetails userDetails = userService.loadUserByUsername(savedUser.getEmail());
        String token = jwtService.generateToken(userDetails);

        AuthResponse response = new AuthResponse(
                token,
                savedUser.getEmail(),
                savedUser.getRole().name(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getId()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // Получаем UserDetails
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);

        // Получаем User для ответа
        User user = userService.findByEmail(userDetails.getUsername());

        AuthResponse response = new AuthResponse(
                token,
                user.getEmail(),
                user.getRole().name(),
                user.getFirstName(),
                user.getLastName(),
                user.getId()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/child-login")
    public ResponseEntity<AuthResponse> childLogin(@RequestParam String pin) {
        UserDetails childUserDetails = userService.getChildUserDetails(pin);
        String token = jwtService.generateToken(childUserDetails);

        ChildProfile childProfile = userService.getChildByPin(pin);

        AuthResponse response = new AuthResponse(
                token,
                childUserDetails.getUsername(),
                "CHILD",
                childProfile.getName(),
                "",
                childProfile.getId()
        );

        return ResponseEntity.ok(response);
    }
}