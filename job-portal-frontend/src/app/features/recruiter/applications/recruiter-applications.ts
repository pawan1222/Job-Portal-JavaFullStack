import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatDialogModule, MatDialog } from '@angular/material/dialog';
import { RecruiterApiService } from '../../../core/services/recruiter/recruiter-api.service';
import { AuthService } from '../../../core/services/auth/auth.service';
import { ApplicationResponse } from '../../../core/models/recruiter.models';
import { catchError } from 'rxjs/operators';
import { forkJoin, of } from 'rxjs';
import { ApplicationDetailDialog, ScheduleInterviewDialog, OfferCandidateDialog, RejectCandidateDialog } from '../recruiter-dialogs';

@Component({
  selector: 'app-recruiter-applications',
  standalone: true,
  imports: [CommonModule, FormsModule, MatTableModule, MatPaginatorModule, MatDialogModule],
  templateUrl: './recruiter-applications.html',
  styleUrl: './recruiter-applications.css'
})
export class RecruiterApplications implements OnInit {
  private recruiterSvc = inject(RecruiterApiService);
  private authService = inject(AuthService);
  private dialog = inject(MatDialog);

  isLoading = true;
  applications: ApplicationResponse[] = [];
  filtered: ApplicationResponse[] = [];

  searchText = '';
  filterStatus = '';

  displayedColumns = ['id', 'applicantEmail', 'jobTitle', 'status', 'appliedAt', 'resume', 'actions'];

  ngOnInit(): void {
    this.loadAllApplications();
  }

  loadAllApplications(): void {
    this.isLoading = true;
    const user = this.authService.currentUserValue;
    const recruiterEmail = user?.email || '';

    this.recruiterSvc.getJobs(0, 200).subscribe({
      next: (res) => {
        const myJobs = (res.content || []).filter(j =>
          (j.recruiterEmail && j.recruiterEmail === recruiterEmail) ||
          (user?.id && j.recruiterId == user.id)
        );

        if (myJobs.length === 0) {
          this.applications = [];
          this.filtered = [];
          this.isLoading = false;
          return;
        }

        const appRequests = myJobs.map(j =>
          this.recruiterSvc.getJobApplicants(j.id).pipe(catchError(() => of([])))
        );

        forkJoin(appRequests).subscribe({
          next: (allAppsArray) => {
            this.applications = allAppsArray.flat().filter(a => !!a);
            this.applyFilter();
            this.isLoading = false;
          },
          error: () => { this.isLoading = false; }
        });
      },
      error: () => { this.isLoading = false; }
    });
  }

  applyFilter(): void {
    const q = this.searchText.toLowerCase();
    this.filtered = this.applications.filter(a => {
      const matchText = !q || (a.applicantEmail || '').toLowerCase().includes(q) || (a.jobTitle || '').toLowerCase().includes(q);
      const matchStatus = !this.filterStatus || a.status === this.filterStatus;
      return matchText && matchStatus;
    });
  }

  viewDetails(app: ApplicationResponse): void {
    this.dialog.open(ApplicationDetailDialog, { data: { app }, width: '450px' });
  }

  // Workflow Helpers
  canMoveToUnderReview(app: ApplicationResponse): boolean { return app.status === 'APPLIED'; }
  canShortlist(app: ApplicationResponse): boolean { return app.status === 'UNDER_REVIEW'; }
  canScheduleInterview(app: ApplicationResponse): boolean { return app.status === 'SHORTLISTED'; }
  canOffer(app: ApplicationResponse): boolean { return app.status === 'INTERVIEW_SCHEDULED'; }
  canReject(app: ApplicationResponse): boolean { return app.status !== 'OFFERED' && app.status !== 'REJECTED'; }
  isFinalState(app: ApplicationResponse): boolean { return app.status === 'OFFERED' || app.status === 'REJECTED'; }

  // Workflow Actions
  moveToUnderReview(app: ApplicationResponse): void {
    this.recruiterSvc.updateApplicationStatus({ applicationId: app.id, company: app.company || '', status: 'UNDER_REVIEW' }).subscribe(() => this.loadAllApplications());
  }
  moveToShortlist(app: ApplicationResponse): void {
    this.recruiterSvc.updateApplicationStatus({ applicationId: app.id, company: app.company || '', status: 'SHORTLISTED' }).subscribe(() => this.loadAllApplications());
  }
  scheduleInterview(app: ApplicationResponse): void {
    const ref = this.dialog.open(ScheduleInterviewDialog, { data: { app }, width: '450px', disableClose: true });
    ref.afterClosed().subscribe(updated => { if (updated) this.loadAllApplications(); });
  }
  offerCandidate(app: ApplicationResponse): void {
    const ref = this.dialog.open(OfferCandidateDialog, { data: { app }, width: '450px', disableClose: true });
    ref.afterClosed().subscribe(updated => { if (updated) this.loadAllApplications(); });
  }
  rejectCandidate(app: ApplicationResponse): void {
    const ref = this.dialog.open(RejectCandidateDialog, { data: { app }, width: '400px', disableClose: true });
    ref.afterClosed().subscribe(updated => { if (updated) this.loadAllApplications(); });
  }

  getStatusClass(status: string): string {
    const m: Record<string, string> = {
      'APPLIED': 'badge-pending',
      'UNDER_REVIEW': 'badge-reviewing',
      'SHORTLISTED': 'badge-hired',
      'INTERVIEW_SCHEDULED': 'badge-interview',
      'OFFERED': 'badge-offered',
      'REJECTED': 'badge-rejected'
    };
    return m[status] || '';
  }

  countByStatus(status: string): number {
    return this.applications.filter(a => a.status === status).length;
  }
}
