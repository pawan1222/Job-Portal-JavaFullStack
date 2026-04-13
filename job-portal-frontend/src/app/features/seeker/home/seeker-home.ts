import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { SeekerJobService } from '../../../core/services/seeker/seeker-job.service';
import { AuthService } from '../../../core/services/auth/auth.service';
import { JobResponse, ApplicationResponse } from '../../../core/models/seeker.models';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-seeker-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './seeker-home.html',
  styleUrl: './seeker-home.css'
})
export class SeekerHome implements OnInit {
  private seekerSvc = inject(SeekerJobService);
  private authService = inject(AuthService);

  isLoading = true;
  stats = { totalJobs: 0, myApplications: 0, shortlisted: 0, underReview: 0 };
  recentJobs: JobResponse[] = [];
  recentApps: ApplicationResponse[] = [];

  ngOnInit(): void {
    const user = this.authService.currentUserValue;
    const userId = user?.id || 0;

    forkJoin({
      jobs: this.seekerSvc.getAllJobs(0, 50),
      apps: this.seekerSvc.getMyApplications(userId)
    }).subscribe({
      next: ({ jobs, apps }) => {
        this.stats.totalJobs       = jobs.totalElements || jobs.content.length;
        this.stats.myApplications  = apps.length;
        this.stats.shortlisted     = apps.filter(a => a.status?.toUpperCase() === 'SHORTLISTED').length;
        this.stats.underReview     = apps.filter(a => a.status?.toUpperCase() === 'UNDER_REVIEW').length;
        this.recentJobs            = jobs.content.slice(0, 5);
        this.recentApps            = apps.slice(0, 5);
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  getStatusClass(status: string): string {
    const m: Record<string, string> = {
      APPLIED: 'badge-pending', UNDER_REVIEW: 'badge-reviewing',
      SHORTLISTED: 'badge-hired', REJECTED: 'badge-rejected'
    };
    return m[status] || '';
  }
}
