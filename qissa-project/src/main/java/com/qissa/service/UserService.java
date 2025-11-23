package com.qissa.service;

import com.qissa.dto.ChildProfileRequest;
import com.qissa.dto.ChildProfileResponse;
import com.qissa.model.ChildProfile;
import com.qissa.model.User;
import com.qissa.repository.ChildProfileRepository;
import com.qissa.repository.UserRepository;
import com.qissa.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final ChildProfileRepository childProfileRepository;
    private final PasswordEncoder passwordEncoder; // Теперь получаем из отдельного конфига

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        return new UserPrincipal(user);
    }

    @Transactional
    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    // ... остальные методы без изменений
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public ChildProfile createChildProfile(Long parentId, ChildProfileRequest request) {
        User parent = findById(parentId);
        ChildProfile child = new ChildProfile(request.getName(), request.getAge(), parent);
        if (request.getAvatarUrl() != null) {
            child.setAvatarUrl(request.getAvatarUrl());
        }
        return childProfileRepository.save(child);
    }

    @Transactional(readOnly = true)
    public List<ChildProfileResponse> getChildrenByParent(Long parentId) {
        List<ChildProfile> children = childProfileRepository.findByParentId(parentId);
        return children.stream()
                .map(ChildProfileResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ChildProfile getChildByPin(String pin) {
        return childProfileRepository.findByPin(pin)
                .orElseThrow(() -> new RuntimeException("Child profile not found"));
    }

    @Transactional(readOnly = true)
    public User getParentByChildId(Long childId) {
        return userRepository.findParentByChildId(childId)
                .orElseThrow(() -> new RuntimeException("Parent not found for child"));
    }

    @Transactional(readOnly = true)
    public ChildProfile findChildProfileById(Long childProfileId) {
        return childProfileRepository.findById(childProfileId)
                .orElseThrow(() -> new RuntimeException("Child profile not found"));
    }

    public UserDetails getChildUserDetails(String pin) {
        ChildProfile childProfile = getChildByPin(pin);

        return org.springframework.security.core.userdetails.User.builder()
                .username("child_" + childProfile.getId())
                .password("")
                .authorities("ROLE_CHILD")
                .build();
    }

    public ChildProfile getChildProfileByUserDetails(UserDetails userDetails) {
        if (userDetails.getUsername().startsWith("child_")) {
            String childIdStr = userDetails.getUsername().substring(6);
            try {
                Long childId = Long.parseLong(childIdStr);
                return childProfileRepository.findById(childId)
                        .orElseThrow(() -> new RuntimeException("Child profile not found"));
            } catch (NumberFormatException e) {
                throw new RuntimeException("Invalid child username format");
            }
        }
        throw new RuntimeException("Not a child user");
    }

    public UserDetails getChildUserDetailsFromUsername(String username) {
        if (username.startsWith("child_")) {
            String childIdStr = username.substring(6);
            try {
                Long childId = Long.parseLong(childIdStr);
                ChildProfile childProfile = childProfileRepository.findById(childId)
                        .orElseThrow(() -> new RuntimeException("Child profile not found"));

                return org.springframework.security.core.userdetails.User.builder()
                        .username(username)
                        .password("")
                        .authorities("ROLE_CHILD")
                        .build();
            } catch (NumberFormatException e) {
                throw new RuntimeException("Invalid child username format");
            }
        }
        throw new RuntimeException("Not a child username");
    }
}