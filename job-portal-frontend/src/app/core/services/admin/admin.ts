import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface PagedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private apiUrl = 'http://localhost:8080/api/admin';

  constructor(private http: HttpClient) {}

  getAllUsers(page = 0, size = 50): Observable<PagedResponse<any>> {
    return this.http.get<PagedResponse<any>>(`${this.apiUrl}/users?page=${page}&size=${size}`);
  }

  deleteUser(userId: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/users/${userId}`);
  }

  getAllJobs(page = 0, size = 50): Observable<PagedResponse<any>> {
    return this.http.get<PagedResponse<any>>(`${this.apiUrl}/jobs?page=${page}&size=${size}`);
  }

  deleteJob(jobId: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/jobs/${jobId}`);
  }

  getAllApplications(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/applications`);
  }

  deleteApplication(appId: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/applications/${appId}`);
  }
}
