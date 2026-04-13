import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ApplicationResponse {
  id: number;
  jobId: number;
  jobTitle: string;
  company: string;
  applicantId: number;
  applicantEmail: string;
  resumeUrl: string;
  status: string; // PENDING, REVIEWING, ACCEPTED, REJECTED
  appliedAt: string;
}

@Injectable({
  providedIn: 'root'
})
export class ApplicationService {
  private apiUrl = 'http://localhost:8080/api/applications';

  constructor(private http: HttpClient) {}

  apply(jobId: number, applicantEmail: string, jobTitle: string, company: string, file: File): Observable<ApplicationResponse> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('jobId', jobId.toString());
    formData.append('applicantEmail', applicantEmail);
    formData.append('jobTitle', jobTitle);
    formData.append('company', company);

    return this.http.post<ApplicationResponse>(`${this.apiUrl}/apply`, formData);
  }

  getUserApplications(userId: number): Observable<ApplicationResponse[]> {
    return this.http.get<ApplicationResponse[]>(`${this.apiUrl}/user/${userId}`);
  }

  getJobApplicants(jobId: number): Observable<ApplicationResponse[]> {
    return this.http.get<ApplicationResponse[]>(`${this.apiUrl}/job/${jobId}`);
  }

  updateStatus(applicationId: number, status: string): Observable<ApplicationResponse> {
    return this.http.put<ApplicationResponse>(`${this.apiUrl}/status`, { applicationId, status });
  }
}
