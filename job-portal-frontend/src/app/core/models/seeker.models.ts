// src/app/core/models/seeker.models.ts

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

export interface JobFilter {
  title?: string;
  location?: string;
  companyName?: string;
  minSalary?: number;
  maxSalary?: number;
  minExperience?: number;
  maxExperience?: number;
}

export interface ApplicationRequest {
  jobId: number;
  applicantEmail: string;
  jobTitle: string;
  company: string;
}

export interface ApplicationResponse {
  id: number;
  userId?: number;
  jobId: number;
  jobTitle?: string;
  applicantEmail?: string;
  resumeUrl?: string;
  company?: string;
  status: 'APPLIED' | 'UNDER_REVIEW' | 'SHORTLISTED' | 'REJECTED';
  appliedAt: string;
}

export interface SeekerStats {
  totalJobs: number;
  myApplications: number;
  shortlisted: number;
  underReview: number;
}
