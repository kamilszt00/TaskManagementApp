package com.kamil.TaskManagement.controller;


import com.kamil.TaskManagement.DTO.*;
import com.kamil.TaskManagement.model.Task;
import com.kamil.TaskManagement.model.UserPrincipal;
import com.kamil.TaskManagement.service.ProjectService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/project")
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request) {
        return projectService.createProject(request);

    }
    @PreAuthorize("@projectSecurity.isManager(#id,authentication) or @projectSecurity.isAssignee(#id,authentication) or hasAuthority('ADMIN')")
    @GetMapping("/project/{id}")
    public ResponseEntity<ProjectSummary> getProject(@PathVariable Integer id) {
        return projectService.getProject(id);

    }
    @PreAuthorize("@projectSecurity.isManager(#id,authentication) or hasAuthority('ADMIN')")
    @PatchMapping("/project/{id}")
    public ResponseEntity<ProjectResponse> updateProject(@Valid @RequestBody UpdateProjectRequest request, @PathVariable Integer id) {
        return projectService.updateProject(request, id);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/project/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Integer id,@RequestParam(required = false) Integer projectId) {
        return projectService.deleteProject(id, projectId);
    }



    @PreAuthorize("@projectSecurity.isManager(#id,authentication) or hasAuthority('ADMIN')")
    @PostMapping("/project/{id}/assignees")
    public ResponseEntity<Void> addAssigneesToProject(@PathVariable Integer id,@RequestBody AssigneesRequest request) {
        return projectService.addAssigneesToProject(id, request);
    }


    @PreAuthorize("@projectSecurity.isManager(#project_id,authentication) or hasAuthority('ADMIN')")
    @DeleteMapping("/project/{project_id}/assignees/{assignee_id}")
    public ResponseEntity<Void> deleteAssigneeFromProject(@PathVariable Integer project_id, @PathVariable Integer assignee_id) {
        return projectService.deleteAssigneeFromProject(project_id,assignee_id);
    }
    @PreAuthorize("hasAnyAuthority('MANAGER','ADMIN','EMPLOYEE')")
    @GetMapping("/project/mine")
    public ResponseEntity<List<ProjectSummary>> getMyProjects(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return projectService.getMyProjects(userPrincipal);
    }

    @PreAuthorize("@projectSecurity.isManager(#project_id,authentication) or @projectSecurity.isAssignee(#project_id,authentication) or hasAuthority('ADMIN')")
    @GetMapping("/project/{project_id}/tasks")
    public ResponseEntity<List<TaskResponse>> getMyTasksPerProject(@PathVariable Integer project_id, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        return projectService.getMyTasksPerProject(project_id, userPrincipal);
    }

    @PreAuthorize("@projectSecurity.isManager(#project_id,authentication) or hasAuthority('ADMIN')")
    @GetMapping("/project/{project_id}/assignees")
    public ResponseEntity<List<UsersSummary>> getAssigneesOfProject(@PathVariable Integer project_id) {
        return projectService.getAssigneesOfProject(project_id);
    }




}