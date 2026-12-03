import {inject, Service, signal} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Router} from '@angular/router';
import {CreateProjectRequest, Project, UpdateProjectRequest} from './project.model';
import {environment} from '../environments/environment';
import {User} from './user.model';

@Service()
export class ProjectService {
  httpClient = inject(HttpClient);
  router = inject(Router);
  projects = signal<Project[]>([]);
  selectedProject = signal<Project | null>(null);
  errorMessage = signal<string | null>(null);
  members = signal<User[]>([])


  loadMyProjects() {
    this.httpClient.get<Project[]>(`${environment.apiUrl}/project/mine`).subscribe({
      next: projects => {
        this.projects.set(projects);
        this.errorMessage.set(null);
      },
      error: err => this.errorMessage.set(err.error?.message ?? "Could not load the projects"),
    })
  }

  loadProject(id : number) {
    this.httpClient.get<Project>(`${environment.apiUrl}/project/${id}`).subscribe({
      next: project => {
        this.selectedProject.set(project);
        this.errorMessage.set(null);
      },
      error: err => this.errorMessage.set(err.error?.message ?? "Could not load the project")
    })
  }

  createProject(request: CreateProjectRequest) {
    this.httpClient.post<Project>(`${environment.apiUrl}/project`, request).subscribe({
      next: project => {
        this.errorMessage.set(null);
        // The backend returns the saved project, so we can open it by its new id
        this.router.navigate(['/projects', project.id]);
      },
      error: err => this.errorMessage.set(err.error?.message ?? "Cannot create the project")
    })
  }

  updateProject(id: number, request: UpdateProjectRequest) {
    this.httpClient.patch(`${environment.apiUrl}/project/${id}`, request).subscribe({
      next: () => {
        this.router.navigate(['/projects', id]);
        this.errorMessage.set(null);
      },
      error: err => this.errorMessage.set(err.error?.message ?? "Cannot update the project")
    })
  }

  // The backend has no plain delete: unfinished tasks move to targetProjectId, completed ones are deleted
  // targetProjectId null: delete the project with all its tasks; otherwise move the unfinished tasks there
  deleteProject(id: number, targetProjectId: number | null) {
    const params: Record<string, number> = targetProjectId === null ? {} : {projectId: targetProjectId};
    this.httpClient.delete(`${environment.apiUrl}/project/${id}`, {params}).subscribe({
      next: () => {
        this.errorMessage.set(null);
        this.selectedProject.set(null);
        // Back to the list, not to /projects/<target>: going from one project page to another
        // reuses the same ProjectDetails, its constructor does not run again and it would show stale data
        this.router.navigate(['/projects']);
      },
      error: err => this.errorMessage.set(err.error?.message ?? "Cannot delete the project")
    })
  }

  loadMembers(id:number) {
    this.httpClient.get<User[]>(`${environment.apiUrl}/project/${id}/assignees`).subscribe({
      next: users => {
          this.members.set(users);
          this.errorMessage.set(null);
        },
      error: err => this.errorMessage.set(err.error?.message ?? "Members could not be loaded")
    })
    }

    addMembers(projectId:number,usersID: number[]) {
      this.httpClient.post(`${environment.apiUrl}/project/${projectId}/assignees`,{ usersID }).subscribe({
        next: () => this.loadMembers(projectId),
        error: err => this.errorMessage.set(err.error?.message ?? "Could not add members")
      })
    }

    removeMembers(projectId:number, userId:number) {
    this.httpClient.delete(`${environment.apiUrl}/project/${projectId}/assignees/${userId}`).subscribe({
      next: () => this.members.update(users => users.filter(user => user.id !== userId)),
      error: err => this.errorMessage.set(err.error?.message ?? "Could not remove member"),
    })
    }

  clear() {
    this.projects.set([]);
    this.selectedProject.set(null);
    this.errorMessage.set(null);
    this.members.set([]);
  }

}
