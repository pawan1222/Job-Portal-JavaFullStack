import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { JobRequest, JobResponse, PagedJobResponse, ApplicationResponse, StatusUpdateRequest } from '../../models/recruiter.models';

@Injectable({ providedIn: 'root' })
export class RecruiterApiService {
  // Use API Gateway for all calls
  private jobBase = 'http://localhost:8080/api/jobs';
  private appBase = 'http://localhost:8080/api/applications';

  constructor(private http: HttpClient) {}

  // ---- JOBS ----
  createJob(jobData: JobRequest): Observable<JobResponse> {
    return this.http.post<JobResponse>(this.jobBase, jobData);
  }

  getJobs(page = 0, size = 50): Observable<PagedJobResponse> {
    return this.http.get<PagedJobResponse>(`${this.jobBase}?page=${page}&size=${size}&sortBy=createdAt&direction=desc`);
  }

  getJobsByRecruiter(recruiterId: number, page = 0, size = 100): Observable<PagedJobResponse> {
    return this.http.get<PagedJobResponse>(`${this.jobBase}/recruiter/${recruiterId}?page=${page}&size=${size}&sortBy=createdAt&direction=desc`);
  }

  getJobById(id: number): Observable<JobResponse> {
    return this.http.get<JobResponse>(`${this.jobBase}/${id}`);
  }

  updateJob(id: number, jobData: Partial<JobRequest>): Observable<JobResponse> {
    return this.http.put<JobResponse>(`${this.jobBase}/${id}`, jobData);
  }

  deleteJob(id: number): Observable<any> {
    return this.http.delete(`${this.jobBase}/${id}`);
  }

  // ---- APPLICATIONS ----
  getJobApplicants(jobId: number): Observable<ApplicationResponse[]> {
    return this.http.get<ApplicationResponse[]>(`${this.appBase}/job/${jobId}`);
  }

  getAllApplications(): Observable<ApplicationResponse[]> {
    // Fallback if needed for dashboard count (assuming recruiter only gets their own or they do it logically in backend)
    return this.http.get<ApplicationResponse[]>(this.appBase);
  }

  updateApplicationStatus(statusData: StatusUpdateRequest): Observable<ApplicationResponse> {
    return this.http.put<ApplicationResponse>(`${this.appBase}/status`, statusData);
  }

  scheduleInterview(data: { applicationId: number; interviewLink: string; interviewDateTime: string; interviewMessage?: string }): Observable<ApplicationResponse> {
    return this.http.put<ApplicationResponse>(`${this.appBase}/interview-schedule`, data);
  }

  offerCandidate(applicationId: number, offerMessage: string, offerLetterPdf: File): Observable<ApplicationResponse> {
    const formData = new FormData();
    formData.append('applicationId', applicationId.toString());
    formData.append('offerMessage', offerMessage);
    formData.append('offerLetterPdf', offerLetterPdf);
    return this.http.put<ApplicationResponse>(`${this.appBase}/offer`, formData);
  }

  rejectCandidate(data: { applicationId: number; rejectionMessage?: string }): Observable<ApplicationResponse> {
    return this.http.put<ApplicationResponse>(`${this.appBase}/reject`, data);
  }
}
