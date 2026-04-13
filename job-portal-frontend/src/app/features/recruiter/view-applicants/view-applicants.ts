import { Component, OnInit, inject, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatDialogModule, MatDialog, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatSnackBarModule, MatSnackBar } from '@angular/material/snack-bar';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';

import { RecruiterApiService } from '../../../core/services/recruiter/recruiter-api.service';
import { ApplicationResponse, StatusUpdateRequest } from '../../../core/models/recruiter.models';
import { UpdateStatusDialog, ApplicationDetailDialog, ScheduleInterviewDialog, OfferCandidateDialog, RejectCandidateDialog } from '../recruiter-dialogs';


// --- MAIN VIEW APPLICANTS COMPONENT ---
@Component({
  selector: 'app-view-applicants',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, MatTableModule, MatPaginatorModule, MatDialogModule],
  templateUrl: './view-applicants.html',
  styleUrl: './view-applicants.css'
})
export class ViewApplicants implements OnInit {
  private recruiterSvc = inject(RecruiterApiService);
  private route = inject(ActivatedRoute);
  private dialog = inject(MatDialog);

  jobId: number | null = null;
  applications: ApplicationResponse[] = [];
  filtered: ApplicationResponse[] = [];
  isLoading = true;

  searchText = '';
  filterStatus = '';

  displayedColumns = ['id', 'applicantEmail', 'jobTitle', 'status', 'appliedAt', 'resume', 'actions'];

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('jobId');
    if (idParam) {
      this.jobId = Number(idParam);
      this.loadApplicants();
    } else {
      this.isLoading = false;
    }
  }

  loadApplicants(): void {
    if (!this.jobId) return;
    this.isLoading = true;
    this.recruiterSvc.getJobApplicants(this.jobId).subscribe({
      next: (apps) => {
        this.applications = apps || [];
        this.applyFilter();
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  applyFilter(): void {
    const q = this.searchText.toLowerCase();
    this.filtered = this.applications.filter(a => {
      const matchText = !q || (a.applicantEmail || '').toLowerCase().includes(q);
      const matchStatus = !this.filterStatus || a.status === this.filterStatus;
      return matchText && matchStatus;
    });
  }

  viewDetails(app: ApplicationResponse): void {
    this.dialog.open(ApplicationDetailDialog, { data: { app }, width: '450px' });
  }

  // Helper Methods for UI Logic
  canMoveToUnderReview(app: ApplicationResponse): boolean {
    return app.status === 'APPLIED';
  }

  canShortlist(app: ApplicationResponse): boolean {
    return app.status === 'UNDER_REVIEW';
  }

  canScheduleInterview(app: ApplicationResponse): boolean {
    return app.status === 'SHORTLISTED';
  }

  canOffer(app: ApplicationResponse): boolean {
    return app.status === 'INTERVIEW_SCHEDULED';
  }

  canReject(app: ApplicationResponse): boolean {
    return app.status !== 'OFFERED' && app.status !== 'REJECTED';
  }

  isFinalState(app: ApplicationResponse): boolean {
    return app.status === 'OFFERED' || app.status === 'REJECTED';
  }

  // Action Methods
  moveToUnderReview(app: ApplicationResponse): void {
    this.recruiterSvc.updateApplicationStatus({ applicationId: app.id, company: app.company || '', status: 'UNDER_REVIEW' }).subscribe(() => this.loadApplicants());
  }

  moveToShortlist(app: ApplicationResponse): void {
    this.recruiterSvc.updateApplicationStatus({ applicationId: app.id, company: app.company || '', status: 'SHORTLISTED' }).subscribe(() => this.loadApplicants());
  }

  scheduleInterview(app: ApplicationResponse): void {
    const ref = this.dialog.open(ScheduleInterviewDialog, { data: { app }, width: '450px', disableClose: true });
    ref.afterClosed().subscribe(updated => {
      if (updated) this.loadApplicants();
    });
  }

  offerCandidate(app: ApplicationResponse): void {
    const ref = this.dialog.open(OfferCandidateDialog, { data: { app }, width: '450px', disableClose: true });
    ref.afterClosed().subscribe(updated => {
      if (updated) this.loadApplicants();
    });
  }

  rejectCandidate(app: ApplicationResponse): void {
    const ref = this.dialog.open(RejectCandidateDialog, { data: { app }, width: '400px', disableClose: true });
    ref.afterClosed().subscribe(updated => {
      if (updated) this.loadApplicants();
    });
  }

  getStatusClass(status: string): string {
    const m: Record<string, string> = {
      'PENDING': 'badge-pending',
      'APPLIED': 'badge-pending',
      'REVIEWING': 'badge-reviewing',
      'UNDER_REVIEW': 'badge-reviewing',
      'SHORTLISTED': 'badge-hired',
      'INTERVIEW_SCHEDULED': 'badge-interview',
      'OFFERED': 'badge-offered',
      'REJECTED': 'badge-rejected'
    };
    return m[status] || '';
  }
}
