import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { RecruiterApiService } from '../../../core/services/recruiter/recruiter-api.service';
import { AuthService } from '../../../core/services/auth/auth.service';
import { JobResponse, ApplicationResponse } from '../../../core/models/recruiter.models';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { MatDialog } from '@angular/material/dialog';
import { ApplicationDetailDialog } from '../recruiter-dialogs';

@Component({
  selector: 'app-recruiter-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './recruiter-home.html',
  styleUrl: './recruiter-home.css'
})
export class RecruiterHome implements OnInit {
  private recruiterSvc = inject(RecruiterApiService);
  private authService = inject(AuthService);
  private dialog = inject(MatDialog);

  isLoading = true;
  stats = { totalJobs: 0, totalApplicants: 0, activeJobs: 0, shortlisted: 0 };
  recentJobs: JobResponse[] = [];
  recentApps: ApplicationResponse[] = [];

  ngOnInit(): void {
    const user = this.authService.currentUserValue;
    const userId = user?.id;

    if (!userId) {
      console.warn('No recruiter ID found in session');
      this.isLoading = false;
      return;
    }

    this.recruiterSvc.getJobsByRecruiter(userId, 0, 100).subscribe({
      next: (res) => {
        if (!res) {
          this.isLoading = false;
          return;
        }

        const myJobs = res.content || [];
        this.stats.totalJobs = myJobs.length;
        this.stats.activeJobs = myJobs.length; 
        this.recentJobs = myJobs.slice(0, 5);

        const myJobIds = myJobs.map(j => j.id).filter(id => id != null);

        if (myJobIds.length === 0) {
          this.stats.totalApplicants = 0;
          this.stats.shortlisted = 0;
          this.recentApps = [];
          this.isLoading = false;
          return;
        }

        const appRequests = myJobIds.map(id => 
          this.recruiterSvc.getJobApplicants(id).pipe(
            catchError(err => {
              console.error(`Failed to fetch applicants for job ${id}:`, err);
              return of([]); 
            })
          )
        );
        
        forkJoin(appRequests).subscribe({
          next: (allAppsArray) => {
            const myApps: ApplicationResponse[] = ([] as ApplicationResponse[]).concat(...(allAppsArray || []));

            this.stats.totalApplicants = myApps.length;
            this.stats.shortlisted = myApps.filter(a => a && a.status === 'SHORTLISTED').length;

            this.recentApps = [...myApps].reverse().slice(0, 4);
            this.isLoading = false;
          },
          error: (err) => {
            console.error('Failed to fetch matched applications:', err);
            this.isLoading = false;
          }
        });

      },
      error: (err) => { 
        console.error('Failed to load recruiter jobs:', err);
        this.isLoading = false; 
      }
    });
  }

  getStatusClass(status: string): string {
    const m: Record<string, string> = {
      'PENDING': 'badge-pending',
      'APPLIED': 'badge-pending',
      'REVIEWING': 'badge-reviewing',
      'UNDER_REVIEW': 'badge-reviewing',
      'SHORTLISTED': 'badge-hired',
 
      'REJECTED': 'badge-rejected'
    };
    return m[status] || '';
  }

  viewDetails(app: ApplicationResponse): void {
    this.dialog.open(ApplicationDetailDialog, { data: { app }, width: '450px' });
  }
}
