import {Component, inject} from '@angular/core';
import {ProjectService} from '../project.service';
import {MatCard, MatCardContent} from '@angular/material/card';
import {RouterLink} from '@angular/router';
import {MatIcon} from '@angular/material/icon';
import {MatButton} from '@angular/material/button';
import {AuthService} from '../task-list/auth.service';


@Component({
  imports: [
    MatCard,
    MatCardContent,
    RouterLink,
    MatIcon,
    MatButton,
  ],
  selector: 'app-project-list',
  styleUrl: './project-list.css',
  templateUrl: './project-list.html',
})
export class ProjectList {
  projectService = inject(ProjectService);
  authService = inject(AuthService);

  constructor() {
    this.projectService.loadMyProjects();
  }
}
