import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AdminApiService } from '../../../core/services/admin/admin-api.service';
import { AdminUser, AdminJob, AdminApplication, PagedResponse } from '../../../core/models/admin.models';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class AdminDashboard implements OnInit {
  isLoading = true;

  stats = { totalUsers: 0, totalJobs: 0, totalApplications: 0, totalRecruiters: 0 };

  recentUsers: AdminUser[] = [];
  recentJobs: AdminJob[] = [];
  recentApplications: AdminApplication[] = [];

  constructor(private adminApi: AdminApiService) {}

  ngOnInit(): void {
    forkJoin({
      users: this.adminApi.getAllUsers(0, 100).pipe(catchError(() => of({ content: [], totalElements: 0 } as any))),
      jobs:  this.adminApi.getAllJobs(0, 100).pipe(catchError(() => of({ content: [], totalElements: 0 } as any))),
      apps:  this.adminApi.getAllApplications().pipe(catchError(() => of({ content: [], totalElements: 0 } as any)))
    }).subscribe({
      next: ({ users, jobs, apps }) => {
        // Safe assignment for users
        const usersList = users?.content || (Array.isArray(users) ? users : []);
        this.stats.totalUsers = users?.totalElements ?? usersList.length;
        this.recentUsers = usersList.slice(0, 5);
        this.stats.totalRecruiters = usersList.filter((u: any) => u.role === 'RECRUITER').length;

        // Safe assignment for jobs
        const jobsList = jobs?.content || (Array.isArray(jobs) ? jobs : []);
        this.stats.totalJobs = jobs?.totalElements ?? jobsList.length;
        this.recentJobs = jobsList.slice(0, 5);
        
        // Safe assignment for applications
        const appsList = apps?.content || (Array.isArray(apps) ? apps : []);
        this.stats.totalApplications = apps?.totalElements ?? appsList.length;
        this.recentApplications = appsList.slice(0, 5);
        
        this.isLoading = false;
      },
      error: () => { 
        this.isLoading = false; 
      }
    });
  }

  getStatusClass(status: string): string {
    const map: Record<string, string> = {
      PENDING: 'badge-pending', REVIEWING: 'badge-reviewing',
      ACCEPTED: 'badge-hired',  REJECTED: 'badge-rejected'
    };
    return map[status] || '';
  }
}
