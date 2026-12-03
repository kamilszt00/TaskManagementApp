import {inject, Service, signal} from '@angular/core';
import {CreateUserRequest, User} from './user.model';
import {HttpClient} from '@angular/common/http';
import {environment} from '../environments/environment';
import {Router} from '@angular/router';


@Service()
export class UserService {
  employees = signal<User[]>([]);
  managers = signal<User[]>([]);
  admins = signal<User[]>([]);
  errorMessage = signal<string | null>(null);
  httpClient = inject(HttpClient);
  router = inject(Router);

  loadEmployees() {
    this.httpClient.get<User[]>(`${environment.apiUrl}/user?role=EMPLOYEE`).subscribe({
      next: users => {
        this.employees.set(users);
      },
      error: err => this.errorMessage.set(err.error?.message ?? "Cannot load Employees")
    })
  }
  loadManagers() {
    this.httpClient.get<User[]>(`${environment.apiUrl}/user?role=MANAGER`).subscribe({
      next: users => {
        this.managers.set(users);
      },
      error: err => this.errorMessage.set(err.error?.message ?? "Cannot load Managers")
    })
  }
  loadAdmins() {
    this.httpClient.get<User[]>(`${environment.apiUrl}/user?role=ADMIN`).subscribe({
      next: users => {
        this.admins.set(users);
      },
      error: err => this.errorMessage.set(err.error?.message ?? "Cannot load admins")
    })
  }
  createUser(request: CreateUserRequest) {
    this.httpClient.post(`${environment.apiUrl}/user`, request).subscribe({
      next: () => {
        this.router.navigate(['/users']);
        this.errorMessage.set(null);
      },
      // 409 from the backend names the duplicate username or email; the fallback is for network errors
      error: err => this.errorMessage.set(err.error?.message ?? "Cannot create the user.")
    })
  }

  deleteUser(id: number) {
    this.httpClient.delete(`${environment.apiUrl}/user/${id}`).subscribe({
      next: () => {
        this.errorMessage.set(null);
        // We don't know which role list the user was in, so reload all three
        this.loadEmployees();
        this.loadManagers();
        this.loadAdmins();
      },
      // 409 from the backend says how many projects/tasks are in the way; the fallback is for network errors
      error: err => this.errorMessage.set(err.error?.message ?? "Cannot delete the user.")
    })
  }

  clear() {
    this.errorMessage.set(null);
    this.employees.set([]);
    this.admins.set([]);
    this.managers.set([]);
  }

}
