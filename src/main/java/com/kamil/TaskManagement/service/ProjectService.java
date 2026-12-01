package com.kamil.TaskManagement.service;


import com.kamil.TaskManagement.DTO.*;

import com.kamil.TaskManagement.exception.ArgumentsEqualException;
import com.kamil.TaskManagement.exception.InvalidUserRoleException;
import com.kamil.TaskManagement.mapper.ProjectMapper;
import com.kamil.TaskManagement.mapper.TaskMapper;
import com.kamil.TaskManagement.mapper.UserMapper;
import com.kamil.TaskManagement.model.*;
import com.kamil.TaskManagement.repository.ProjectRepository;
import com.kamil.TaskManagement.repository.TaskRepository;
import com.kamil.TaskManagement.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;


@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;
    private final UserMapper userMapper;


    public ResponseEntity<ProjectResponse> createProject(CreateProjectRequest request) {
        Project project = projectMapper.toRequest(request);
        project.setCreatedAt(LocalDateTime.now());
        project.setManager(userRepository.getReferenceById(request.getManagerID()));
        User userManager = userRepository.findById(request.getManagerID()).orElseThrow(() -> new EntityNotFoundException("Manager not found"));
        if (userManager.getRole().equals(UserRole.MANAGER)) {
            project.setManager(userManager);
        } else {
            throw new InvalidUserRoleException("User is not a manager");
        }
        ProjectResponse projectResponse = projectMapper.toResponse(projectRepository.save(project));
        return ResponseEntity
                .status(HttpStatusCode.valueOf(201))
                .body(projectResponse);
    }
    public ResponseEntity<ProjectSummary> getProject(Integer id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project not found"));
        return ResponseEntity.ok(projectMapper.toResponseSummary(project));
    }
    @Transactional
    public ResponseEntity<ProjectResponse> updateProject(UpdateProjectRequest request, Integer id) {
            Project projectToUpdate = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project not found"));
            if(request.getName() != null) projectToUpdate.setName(request.getName());
            if(request.getDescription() != null) projectToUpdate.setDescription(request.getDescription());
        return ResponseEntity.ok(projectMapper.toResponse(projectToUpdate));
    }
    @Transactional
    // projectToReassignId == null: plain delete, every task of the project is deleted.
    // Otherwise a merge: unfinished tasks move to that project, completed ones are deleted.
    public ResponseEntity<Void> deleteProject(Integer projectToDeleteId, Integer projectToReassignId) {
        if (projectToDeleteId.equals(projectToReassignId)) {throw new ArgumentsEqualException("You cannot reassign to the same project");}
        Project projectToDelete = projectRepository.findById(projectToDeleteId)
                .orElseThrow(() -> new EntityNotFoundException("Project to delete not found"));
        if (projectToReassignId == null) {
            taskRepository.deleteAll(taskRepository.findAllByProject(projectToDelete));
        } else {
            Project projectToReassign = projectRepository.findById(projectToReassignId)
                    .orElseThrow(() -> new EntityNotFoundException("Project to reassign not found"));
            List<Task> incompletedTasks = taskRepository.findIncompletedTasks(projectToDeleteId);
            incompletedTasks.forEach(task -> task.setProject(projectToReassign));
            // Ask for COMPLETED tasks explicitly instead of "all tasks of the project":
            // the moved tasks are only changed in memory so far, so the result must not depend on when Hibernate flushes them
            taskRepository.deleteAll(taskRepository.findAllByProjectAndStatus(projectToDelete, TaskStatus.COMPLETED));
        }
        projectRepository.delete(projectToDelete);
        return ResponseEntity.noContent().build();
    }


    @Transactional
    public ResponseEntity<Void> addAssigneesToProject(Integer projectID, AssigneesRequest request) {
        Project project = projectRepository.findById(projectID)
                .orElseThrow(() -> new EntityNotFoundException("Project not found"));
        List<User> usersToAdd = userRepository.findAllById(request.getUsersID());
        if (usersToAdd.size() != request.getUsersID().size()) {
            throw new EntityNotFoundException("User do not exist");
        }
        project.getAssignees().addAll(usersToAdd);
        return ResponseEntity.noContent().build();
    }

    @Transactional
    public ResponseEntity<Void> deleteAssigneeFromProject(Integer projectID, Integer assigneeID) {
        Project project = projectRepository.findById(projectID)
                .orElseThrow(() -> new EntityNotFoundException("Project not found"));
        if (!project.getAssignees().removeIf(assignee -> assignee.getId().equals(assigneeID))) {
            throw new EntityNotFoundException("User not found");
        }
        return ResponseEntity.noContent().build();
    }

    public ResponseEntity<List<ProjectSummary>> getMyProjects(UserPrincipal userPrincipal) {
        User user = userPrincipal.getUser();
        List<Project> myProjects = new ArrayList<>();
        List<ProjectSummary> summaries = new ArrayList<>();
        switch (user.getRole()) {
            case ADMIN -> myProjects = projectRepository.findAll();
            case MANAGER -> myProjects = projectRepository.findByManager_Id(user.getId());
            case EMPLOYEE -> myProjects = projectRepository.findByAssignees_Id(user.getId());
            case null -> throw new InvalidUserRoleException("Wrong role, something went wrong");
        }
        myProjects.forEach( project -> {
            summaries.add(projectMapper.toResponseSummary(project));
                }

        );
        return ResponseEntity.ok(summaries);
    }

    public ResponseEntity<List<TaskResponse>> getMyTasksPerProject(Integer id, UserPrincipal userPrincipal) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project not found"));
        User user = userPrincipal.getUser();
        List<Task> myTasks = new ArrayList<>();
        List<TaskResponse> myTasksToReturn = new ArrayList<>();
        switch (user.getRole()) {
            case EMPLOYEE -> myTasks = taskRepository.findAllByProjectAndUser(project ,user);
            case ADMIN,MANAGER -> myTasks = taskRepository.findAllByProject(project);
            case null -> throw new InvalidUserRoleException("Wrong role, something went wrong");
        }

        myTasks.forEach( task -> {
            myTasksToReturn.add(taskMapper.toResponse(task));
        });
        return ResponseEntity.ok(myTasksToReturn);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ResponseEntity<List<UsersSummary>> getAssigneesOfProject(Integer id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project not found"));
        Set<User> usersOfProject = project.getAssignees();
        List<UsersSummary> assignees = usersOfProject.stream()
                .map(userMapper::toSummary)
                .sorted(Comparator.comparing(UsersSummary::getUsername))
                .toList();
        return ResponseEntity.ok(assignees);

    }





}
