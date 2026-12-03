package com.kamil.TaskManagement.service;

import com.kamil.TaskManagement.DTO.CreateUserRequest;
import com.kamil.TaskManagement.DTO.UserResponse;
import com.kamil.TaskManagement.exception.AlreadyExistsException;
import com.kamil.TaskManagement.exception.EntityInUseException;
import com.kamil.TaskManagement.mapper.UserMapper;
import com.kamil.TaskManagement.model.Project;
import com.kamil.TaskManagement.model.Task;
import com.kamil.TaskManagement.model.User;
import com.kamil.TaskManagement.model.UserRole;
import com.kamil.TaskManagement.repository.ProjectRepository;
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
import java.util.List;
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
    private ProjectRepository projectRepository;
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

    @Nested
    @DisplayName("Delete User tests")
    class DeleteUserTests {
        @Test
        @DisplayName("Should remove the user from project members and delete them")
        public void shouldDeleteUserAndRemoveMemberships() {
            User user = User.builder().id(1).username("emp").role(UserRole.EMPLOYEE).build();
            Project project = Project.builder().id(5).assignees(new HashSet<>(Set.of(user))).build();

            Mockito.when(userRepository.findById(1)).thenReturn(Optional.of(user));
            Mockito.when(projectRepository.findByManager_Id(1)).thenReturn(List.of());
            Mockito.when(projectRepository.findByAssignees_Id(1)).thenReturn(List.of(project));

            ResponseEntity<Void> response = userService.deleteUser(1);

            assertThat(project.getAssignees()).isEmpty();
            Mockito.verify(userRepository).delete(user);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        }

        @Test
        @DisplayName("Should refuse to delete a user who manages a project")
        public void shouldRefuseWhenUserManagesProject() {
            User manager = User.builder().id(2).username("man").role(UserRole.MANAGER).build();
            Mockito.when(userRepository.findById(2)).thenReturn(Optional.of(manager));
            Mockito.when(projectRepository.findByManager_Id(2)).thenReturn(List.of(new Project()));

            assertThatThrownBy(() -> userService.deleteUser(2))
                    .isInstanceOf(EntityInUseException.class)
                    .hasMessageContaining("1 project(s)");
            Mockito.verify(userRepository, Mockito.never()).delete(Mockito.any());
        }

        @Test
        @DisplayName("Should refuse to delete a user who has tasks")
        public void shouldRefuseWhenUserHasTasks() {
            User user = User.builder().id(3).username("emp").role(UserRole.EMPLOYEE)
                    .tasks(new HashSet<>(Set.of(new Task(), new Task()))).build();
            Mockito.when(userRepository.findById(3)).thenReturn(Optional.of(user));
            Mockito.when(projectRepository.findByManager_Id(3)).thenReturn(List.of());

            assertThatThrownBy(() -> userService.deleteUser(3))
                    .isInstanceOf(EntityInUseException.class)
                    .hasMessageContaining("2 task(s)");
            Mockito.verify(userRepository, Mockito.never()).delete(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Create User tests")
    class CreateUserTests {
        private final CreateUserRequest request = new CreateUserRequest("anna", "secret", "anna@test.com", "EMPLOYEE");

        @Test
        @DisplayName("Should save the user with a hashed password")
        public void shouldCreateUser() {
            Mockito.when(userRepository.existsByUsername("anna")).thenReturn(false);
            Mockito.when(userRepository.existsByEmail("anna@test.com")).thenReturn(false);
            Mockito.when(passwordEncoder.encode("secret")).thenReturn("hash");
            Mockito.when(userRepository.save(Mockito.any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            ResponseEntity<UserResponse> response = userService.createUser(request);

            Mockito.verify(userRepository).save(Mockito.argThat(user -> user.getPassword().equals("hash")));
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        }

        @Test
        @DisplayName("Should refuse a username that is already taken")
        public void shouldRefuseDuplicateUsername() {
            Mockito.when(userRepository.existsByUsername("anna")).thenReturn(true);

            assertThatThrownBy(() -> userService.createUser(request))
                    .isInstanceOf(AlreadyExistsException.class)
                    .hasMessageContaining("Username");
            Mockito.verify(userRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Should refuse an email that is already in use")
        public void shouldRefuseDuplicateEmail() {
            Mockito.when(userRepository.existsByUsername("anna")).thenReturn(false);
            Mockito.when(userRepository.existsByEmail("anna@test.com")).thenReturn(true);

            assertThatThrownBy(() -> userService.createUser(request))
                    .isInstanceOf(AlreadyExistsException.class)
                    .hasMessageContaining("Email");
            Mockito.verify(userRepository, Mockito.never()).save(Mockito.any());
        }
    }
}
