import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AdminUser, AdminJob, AdminApplication, PagedResponse } from '../../models/admin.models';

@Injectable({ providedIn: 'root' })
export class AdminApiService {
  private base = 'http://localhost:8080/api/admin';  // via API Gateway

  constructor(private http: HttpClient) {}

  // ---- USERS ----
  getAllUsers(page = 0, size = 50): Observable<PagedResponse<AdminUser>> {
    return this.http.get<PagedResponse<AdminUser>>(`${this.base}/users?page=${page}&size=${size}`);
  }

  getUserById(id: number): Observable<AdminUser> {
    return this.http.get<AdminUser>(`${this.base}/users/${id}`);
  }

  getUserByEmail(email: string): Observable<AdminUser> {
    return this.http.get<AdminUser>(`${this.base}/users/email/${email}`);
  }

  updateUser(id: number, data: Partial<AdminUser>): Observable<AdminUser> {
    return this.http.put<AdminUser>(`${this.base}/users/${id}`, data);
  }

  deleteUser(id: number): Observable<any> {
    return this.http.delete(`${this.base}/users/${id}`);
  }

  // ---- JOBS ----
  getAllJobs(page = 0, size = 50): Observable<PagedResponse<AdminJob>> {
    return this.http.get<PagedResponse<AdminJob>>(`${this.base}/jobs?page=${page}&size=${size}`);
  }

  getJobById(jobId: number): Observable<AdminJob> {
    return this.http.get<AdminJob>(`${this.base}/jobs/${jobId}`);
  }

  deleteJob(jobId: number): Observable<any> {
    return this.http.delete(`${this.base}/jobs/${jobId}`);
  }

  // ---- APPLICATIONS ----
  getAllApplications(page = 0, size = 10): Observable<PagedResponse<AdminApplication>> {
    return this.http.get<PagedResponse<AdminApplication>>(`${this.base}/applications?page=${page}&size=${size}`);
  }

  getApplicationById(appId: number): Observable<AdminApplication> {
    return this.http.get<AdminApplication>(`${this.base}/applications/${appId}`);
  }

  deleteApplication(appId: number): Observable<any> {
    return this.http.delete(`${this.base}/applications/${appId}`);
  }
}
