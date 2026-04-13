// src/app/core/models/recruiter.models.ts

export interface JobRequest {
  title: string;
  companyName: string;
  location: string;
  salary: number;
  experience: number;
  description: string;
  recruiterEmail: string;
}

export interface JobResponse {
  id: number;
  title: string;
  companyName: string;
  location: string;
  salary: number;
  experience: number;
  description: string;
  recruiterId?: number;
  recruiterEmail?: string;
  createdAt: string;
}

export interface ApplicationResponse {
  id: number;
  userId?: number;
  jobId: number;
  jobTitle?: string;
  applicantEmail?: string;
  resumeUrl?: string;
  company?: string;
  status: 'APPLIED' | 'UNDER_REVIEW' | 'SHORTLISTED' | 'INTERVIEW_SCHEDULED' | 'OFFERED' | 'REJECTED';
  appliedAt: string;
  interviewLink?: string;
  interviewDateTime?: string;
  interviewMessage?: string;
  interviewScheduledAt?: string;
  offerLetterUrl?: string;
  offerMessage?: string;
  offeredAt?: string;
  rejectedMessage?: string;
}

export interface StatusUpdateRequest {
  applicationId: number;
  company: string;
  status: 'APPLIED' | 'UNDER_REVIEW' | 'SHORTLISTED' | 'INTERVIEW_SCHEDULED' | 'OFFERED' | 'REJECTED';
}

export interface PagedJobResponse {
  content: JobResponse[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}
