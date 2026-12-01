import {Component, computed, inject} from '@angular/core';
import {ActivatedRoute, RouterLink} from '@angular/router';
import {ProjectService} from '../project.service';
import {MatCard, MatCardContent, MatCardHeader, MatCardTitle} from '@angular/material/card';
import {TaskService} from '../task.service';
import {TaskCard} from '../task-card/task-card';
import {MatIcon} from '@angular/material/icon';
import {MatButton, MatIconButton} from '@angular/material/button';
import {AuthService} from '../task-list/auth.service';
import {UserService} from '../userService';
import {FormControl, ReactiveFormsModule} from '@angular/forms';
import {MatFormField, MatLabel} from '@angular/material/input';
import {MatOption, MatSelect} from '@angular/material/select';
import {MatDialog} from '@angular/material/dialog';
import {User} from '../user.model';
import {ConfirmDialog} from '../confirm-dialog/confirm-dialog';
import {ProjectDeleteDialog, ProjectDeleteDialogResult} from '../project-delete-dialog/project-delete-dialog';

@Component({
  imports: [
    RouterLink,
    MatCard,
    MatCardContent,
    MatCardHeader,
    TaskCard,
    MatIcon,
    MatButton,
    MatFormField,
    MatSelect,
    ReactiveFormsModule,
    MatCardTitle,
    MatLabel,
    MatOption,
    MatIconButton
  ],
  selector: 'app-project-details',
  styleUrl: './project-details.css',
  templateUrl: './project-details.html',
})
export class ProjectDetails {
  projectService = inject(ProjectService)
  route = inject(ActivatedRoute)
  taskService = inject(TaskService)
  authService = inject(AuthService);
  userService = inject(UserService);
  dialog = inject(MatDialog);

  availableEmployees = computed(() =>
    this.userService.employees().filter(e => !this.projectService.members().some(m => m.id === e.id))

  );
  protected readonly projectId = Number(this.route.snapshot.paramMap.get('id'));
  // Every project except this one: the places the unfinished tasks can be moved to
  otherProjects = computed(() =>
    this.projectService.projects().filter(p => p.id !== this.projectId)
  );
  selectedEmployee = new FormControl<number | null>(null);

  constructor() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.projectService.loadProject(id);
    this.taskService.loadProjectTasks(id);
    if (this.authService.canManage()) {
      this.userService.loadEmployees();
      this.projectService.loadMembers(id);
    }
  }
  onRemoveMember(user : User) {
      this.dialog.open(ConfirmDialog, {
        data : { title: "Remove user", message: `Do you want to remove ${user.username} from this project?`}
      }).afterClosed().subscribe(confirmed => {
        if (confirmed) {
          this.projectService.removeMembers(this.projectId, user.id);
        }
      })
  }

  onDeleteProject() {
    // For an admin, "my projects" is every project. The list may be empty if the page was opened directly
    this.projectService.loadMyProjects();
    this.dialog.open(ProjectDeleteDialog, {
      data: {projectName: this.projectService.selectedProject()?.name, projects: this.otherProjects}
    }).afterClosed().subscribe((result?: ProjectDeleteDialogResult | null) => {
      // null on Cancel, undefined when closed by clicking outside
      if (result) {
        this.projectService.deleteProject(this.projectId, result.targetProjectId);
      }
    });
  }

  onAddMember() {
    const userId = this.selectedEmployee.value;
    if (userId !== null) {
      this.projectService.addMembers(this.projectId, [userId]);
      this.selectedEmployee.reset();
    }
  }

}
