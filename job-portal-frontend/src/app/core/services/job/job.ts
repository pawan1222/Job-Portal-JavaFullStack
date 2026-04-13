import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface JobResponseDto {
  id: number;
  title: string;
  company: string;
  location: string;
  description: string;
  requirements: string;
  salaryMin?: number;
  salaryMax?: number;
  type: string; 
  createdAt?: string;
  recruiterId?: number;
}

export interface JobFilterDto {
  keyword?: string;
  location?: string;
  type?: string;
  minSalary?: number;
}

@Injectable({
  providedIn: 'root'
})
export class JobService {
  private apiUrl = 'http://localhost:8080/api/jobs';

  constructor(private http: HttpClient) {}

  getAllJobs(page = 0, size = 10, sortBy = 'createdAt', direction = 'desc'): Observable<any> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sortBy', sortBy)
      .set('direction', direction);
    return this.http.get<any>(this.apiUrl, { params });
  }

  getJobById(id: number): Observable<JobResponseDto> {
    return this.http.get<JobResponseDto>(`${this.apiUrl}/${id}`);
  }

  searchJobs(filter: JobFilterDto, page = 0, size = 10, sortBy = 'createdAt', direction = 'desc'): Observable<any> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sortBy', sortBy)
      .set('direction', direction);
    return this.http.post<any>(`${this.apiUrl}/search`, filter, { params });
  }

  createJob(jobData: any): Observable<JobResponseDto> {
    return this.http.post<JobResponseDto>(this.apiUrl, jobData);
  }

  updateJob(id: number, jobData: any): Observable<JobResponseDto> {
    return this.http.put<JobResponseDto>(`${this.apiUrl}/${id}`, jobData);
  }

  deleteJob(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
