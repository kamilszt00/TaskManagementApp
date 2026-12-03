import {computed, inject, Service, signal} from '@angular/core';
import { HttpClient } from '@angular/common/http';
import {Router} from '@angular/router';
import {environment} from '../../environments/environment';
import {Role} from './auth.model';

@Service()
export class AuthService {
  private readonly TOKEN_KEY = "jwtKey";
  httpClient = inject(HttpClient);
  router = inject(Router);
  errorMessage = signal<string | null>(null);
  token = signal<string | null>(localStorage.getItem(this.TOKEN_KEY));


  // The decoded JWT payload, shared by role and username below
  private payload = computed(()=> {
    const token = this.token();
    if (!token) {
      return null;
    }
    const parts = token.split('.');
    const payload = parts[1];

    const payloadBase64 = payload.replaceAll('-', '+').replaceAll('_', '/');
    const text = atob(payloadBase64);
    return JSON.parse(text);
  })
  role = computed(() => (this.payload()?.role ?? null) as Role | null);
  // The backend puts the username in the standard "sub" (subject) claim
  username = computed(() => (this.payload()?.sub ?? null) as string | null);
  canManage = computed(() => this.role() === 'MANAGER' || this.role() === 'ADMIN');
  isAdmin = computed(() => this.role() === 'ADMIN');

  login(credentials : {username: string ;password : string}) {
    this.httpClient.post(`${environment.apiUrl}/authenticate`,credentials,{ responseType: 'text' }).subscribe({
      next: token => {
        this.token.set(token);
        localStorage.setItem(this.TOKEN_KEY,token)
        this.errorMessage.set(null);
        this.router.navigate(['/projects'])
      },
      // 401 = wrong username or password; anything else (0 = no connection, 5xx) is not the user's fault
      error: err => this.errorMessage.set(err.status === 401
        ? "Invalid username or password"
        : "Could not log in. Check your connection and try again."),
    });
  }
  logout() {
    this.token.set(null);
    localStorage.removeItem(this.TOKEN_KEY)
    this.router.navigate(['/login']);
  }





}

