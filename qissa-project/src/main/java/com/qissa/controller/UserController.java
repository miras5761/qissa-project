package com.qissa.controller;

import com.qissa.dto.ChildProfileRequest;
import com.qissa.dto.ChildProfileResponse;
import com.qissa.model.ChildProfile;
import com.qissa.model.User;
import com.qissa.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/children")
    public ResponseEntity<ChildProfile> createChildProfile(
            @RequestBody ChildProfileRequest request,
            @AuthenticationPrincipal User user) {

        if (user.getRole() != User.UserRole.PARENT) {
            throw new RuntimeException("Only parents can create child profiles");
        }

        ChildProfile child = userService.createChildProfile(user.getId(), request);
        return ResponseEntity.ok(child);
    }

    @GetMapping("/children")
    public ResponseEntity<List<ChildProfileResponse>> getChildren(@AuthenticationPrincipal User user) {
        if (user.getRole() != User.UserRole.PARENT) {
            throw new RuntimeException("Only parents can view children");
        }

        List<ChildProfileResponse> children = userService.getChildrenByParent(user.getId());
        return ResponseEntity.ok(children);
    }

    @GetMapping("/profile")
    public ResponseEntity<User> getProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(user);
    }
}