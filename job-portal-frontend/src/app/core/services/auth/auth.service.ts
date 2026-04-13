import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';

export interface User {
  id: number;
  name?: string;
  email: string;
  phone?: string;
  role: 'JOB_SEEKER' | 'RECRUITER' | 'ADMIN';
  token: string;
  createdAt?: string;
}

@Injectable({
  providedIn: 'root'
})

export class AuthService {
  private apiUrl = 'http://localhost:8080/api/auth';
  private userUrl = 'http://localhost:8080/api/user';
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {
    const storedUser = localStorage.getItem('currentUser');
    if (storedUser) {
      this.currentUserSubject.next(JSON.parse(storedUser));
    }
  }

  public get currentUserValue(): User | null {
    return this.currentUserSubject.value;
  }

  login(credentials: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/login`, credentials).pipe(
      tap((response: any) => {
        console.log('Login Response:', response); // Debug Log
        const user: User = {
           id: response.id, 
           name: response.name,
           email: response.email || credentials.email,
           phone: response.phone,
           role: response.role || 'JOB_SEEKER',
           token: response.token,
           createdAt: response.createdAt
        };
        localStorage.setItem('currentUser', JSON.stringify(user));
        this.currentUserSubject.next(user);
      })
    );
  }

  register(userData: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/register`, userData);
  }

  updateProfile(userData: any): Observable<any> {
    return this.http.put<any>(`${this.userUrl}/me`, userData).pipe(
      tap((response: any) => {
        console.log('Update Response:', response); // Debug Log
        const current = this.currentUserValue;
        if (current) {
          const updated: User = {
            ...current,
            name: response.name,
            phone: response.phone,
            email: response.email
          };
          this.updateCurrentUser(updated);
        }
      })
    );
  }

  logout() {
    localStorage.removeItem('currentUser');
    this.currentUserSubject.next(null);
  }

  updateCurrentUser(user: User) {
    localStorage.setItem('currentUser', JSON.stringify(user));
    this.currentUserSubject.next(user);
  }
}
