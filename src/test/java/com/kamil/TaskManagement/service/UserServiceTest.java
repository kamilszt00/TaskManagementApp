package com.kamil.TaskManagement.service;

import com.kamil.TaskManagement.DTO.CreateUserRequest;
import com.kamil.TaskManagement.DTO.UserResponse;
import com.kamil.TaskManagement.mapper.UserMapper;
import com.kamil.TaskManagement.model.Task;
import com.kamil.TaskManagement.model.User;
import com.kamil.TaskManagement.model.UserRole;
import com.kamil.TaskManagement.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {
    @Spy
    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserService userService;

    @Nested
    @DisplayName("Update User tests")
    class UpdateUserTests {
        @Test
        @DisplayName("Should change the existing user, hash the password and keep the tasks")
        public void shouldUpdateExistingUser() {
            Task task = new Task();
            task.setTitle("Write docs");
            User existingUser = User.builder()
                    .id(1)
                    .username("old")
                    .email("old@test.com")
                    .password("oldHash")
                    .role(UserRole.EMPLOYEE)
                    .tasks(new HashSet<>(Set.of(task)))
                    .build();
            CreateUserRequest request = new CreateUserRequest("new", "secret", "new@test.com", "MANAGER");

            Mockito.when(userRepository.findById(1)).thenReturn(Optional.of(existingUser));
            Mockito.when(passwordEncoder.encode("secret")).thenReturn("newHash");

            ResponseEntity<UserResponse> response = userService.updateUser(request, 1);

            assertThat(existingUser.getUsername()).isEqualTo("new");
            assertThat(existingUser.getEmail()).isEqualTo("new@test.com");
            assertThat(existingUser.getRole()).isEqualTo(UserRole.MANAGER);
            assertThat(existingUser.getPassword()).isEqualTo("newHash");
            // The old bug built a new User from the request, which lost the tasks
            assertThat(existingUser.getTasks()).containsExactly(task);
            // No save() call that could store a new object
            Mockito.verify(userRepository, Mockito.never()).save(Mockito.any());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getId()).isEqualTo(1);
            assertThat(response.getBody().getUserTasks()).containsExactly("Write docs");
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when the user does not exist")
        public void shouldThrowWhenUserNotFound() {
            CreateUserRequest request = new CreateUserRequest("new", "secret", "new@test.com", "MANAGER");
            Mockito.when(userRepository.findById(99)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.updateUser(request, 99))
                    .isInstanceOf(EntityNotFoundException.class);
            Mockito.verifyNoInteractions(passwordEncoder);
        }
    }
}
