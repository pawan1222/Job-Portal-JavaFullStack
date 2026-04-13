import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { JobResponse, JobFilter, ApplicationResponse } from '../../models/seeker.models';

export interface JobPageResponse {
  content: JobResponse[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

@Injectable({ providedIn: 'root' })
export class SeekerJobService {
  // All requests go through API Gateway at 8080
  private jobBase = 'http://localhost:8080/api/jobs';
  private appBase = 'http://localhost:8080/api/applications';

  constructor(private http: HttpClient) {}

  // ---- JOBS ----
  getAllJobs(page = 0, size = 12): Observable<JobPageResponse> {
    return this.http.get<JobPageResponse>(
      `${this.jobBase}?page=${page}&size=${size}&sortBy=createdAt&direction=desc`
    );
  }

  getJobById(id: number): Observable<JobResponse> {
    return this.http.get<JobResponse>(`${this.jobBase}/${id}`);
  }

  searchJobs(filter: JobFilter, page = 0, size = 12): Observable<JobPageResponse> {
    return this.http.post<JobPageResponse>(`${this.jobBase}/search?page=${page}&size=${size}&sortBy=createdAt&direction=desc`, filter);
  }

  // ---- APPLICATIONS ----
  applyForJob(formData: FormData): Observable<any> {
    return this.http.post(`${this.appBase}/apply`, formData);
  }

  getMyApplications(userId: number): Observable<ApplicationResponse[]> {
    return this.http.get<ApplicationResponse[]>(`${this.appBase}/user/${userId}`);
  }
}
