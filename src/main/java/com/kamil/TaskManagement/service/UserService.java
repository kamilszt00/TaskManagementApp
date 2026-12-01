package com.kamil.TaskManagement.service;


import com.kamil.TaskManagement.DTO.CreateUserRequest;
import com.kamil.TaskManagement.DTO.UserResponse;
import com.kamil.TaskManagement.DTO.UsersSummary;
import com.kamil.TaskManagement.mapper.UserMapper;
import com.kamil.TaskManagement.model.User;
import com.kamil.TaskManagement.model.UserRole;
import com.kamil.TaskManagement.repository.TaskRepository;
import com.kamil.TaskManagement.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public ResponseEntity<UserResponse> createUser(CreateUserRequest request) {
        User user = userMapper.toRequest(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        return ResponseEntity
                .status(HttpStatusCode.valueOf(201))
                .body(userMapper.toResponse(userRepository.save(user)));
    }

    public ResponseEntity<UserResponse> getUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return ResponseEntity.ok(userMapper.toResponse(user));
    }

    // Change the loaded entity instead of saving a new one built from the request:
    // a new object would have no tasks/comments and an unhashed password.
    // Inside @Transactional the changes are saved at the end without calling save() (like updateProject)
    @Transactional
    public ResponseEntity<UserResponse> updateUser(CreateUserRequest userRequest, Integer id) {
        User userToUpdate = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        userToUpdate.setUsername(userRequest.getUsername());
        userToUpdate.setEmail(userRequest.getEmail());
        userToUpdate.setRole(UserRole.valueOf(userRequest.getRole()));
        userToUpdate.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        return ResponseEntity.ok(userMapper.toResponse(userToUpdate));
    }

    public ResponseEntity<UserResponse> deleteUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
            userRepository.delete(user);
            return ResponseEntity.noContent().build();
    }

    @Transactional(readOnly = true)
    public ResponseEntity<List<UsersSummary>> getUsersByRole(UserRole userRole) {
        List<User> allAssignees = userRepository.findByRoleOrderByUsernameAsc(userRole);
        List<UsersSummary> assignees = allAssignees.stream()
                .map(userMapper::toSummary)
                .sorted(Comparator.comparing(UsersSummary::getUsername))
                .toList();
        return ResponseEntity.ok(assignees);
    }
}
