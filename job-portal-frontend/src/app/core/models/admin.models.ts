// src/app/core/models/admin.models.ts

export interface AdminUser {
  id: number;
  name: string;
  email: string;
  phone?: string;
  role: 'JOB_SEEKER' | 'RECRUITER' | 'ADMIN';
  createdAt: string;
}

export interface AdminJob {
  id: number;
  title: string;
  companyName: string;
  location: string;
  salary: number;
  experience: number;
  description: string;
  recruiterEmail?: string;
  recruiterId?: number;
  createdAt: string;
}

export interface AdminApplication {
  id: number;
  userId?: number;
  jobId: number;
  jobTitle?: string;
  applicantEmail?: string;
  company?: string;
  resumeUrl: string;
  status: 'PENDING' | 'REVIEWING' | 'ACCEPTED' | 'REJECTED';
  appliedAt: string;
}

export interface PagedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface AdminStats {
  totalUsers: number;
  totalJobs: number;
  totalApplications: number;
  totalRecruiters: number;
}
