import { Component, OnInit, inject, ViewChild, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatDialogModule, MatDialog, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatSnackBarModule, MatSnackBar } from '@angular/material/snack-bar';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';

import { RecruiterApiService } from '../../../core/services/recruiter/recruiter-api.service';
import { AuthService } from '../../../core/services/auth/auth.service';
import { JobResponse, JobRequest } from '../../../core/models/recruiter.models';

// --- EDIT DIALOG COMPONENT ---
@Component({
  selector: 'app-edit-job-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './edit-job-dialog.html',
  styleUrl: './manage-jobs.css'
})
export class EditJobDialog {
  private fb = inject(FormBuilder);
  public dialogRef = inject(MatDialogRef<EditJobDialog>);
  public data: { job: JobResponse } = inject(MAT_DIALOG_DATA);
  public recruiterSvc = inject(RecruiterApiService);
  public snackBar = inject(MatSnackBar);

  editForm: FormGroup;
  isSaving = false;

  constructor() {
    const j = this.data.job;
    this.editForm = this.fb.group({
      title: [j.title, [Validators.required, Validators.maxLength(100)]],
      companyName: [j.companyName, [Validators.required]],
      location: [j.location, [Validators.required]],
      salary: [j.salary, [Validators.required, Validators.min(0)]],
      experience: [j.experience, [Validators.required, Validators.min(0)]],
      description: [j.description, [Validators.required, Validators.minLength(20)]]
    });
  }

  onSave(): void {
    if (this.editForm.invalid) return;
    this.isSaving = true;
    this.recruiterSvc.updateJob(this.data.job.id, this.editForm.value).subscribe({
      next: (res) => {
        this.isSaving = false;
        this.snackBar.open('Job updated successfully.', 'Close', { duration: 3000, panelClass: 'success-snackbar' });
        this.dialogRef.close(true);
      },
      error: () => {
        this.isSaving = false;
        this.snackBar.open('Failed to update job.', 'Close', { duration: 3000, panelClass: 'error-snackbar' });
      }
    });
  }
}

// --- MAIN COMPONENT ---
@Component({
  selector: 'app-manage-jobs',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, MatTableModule, MatPaginatorModule, MatDialogModule, MatIconModule],
  templateUrl: './manage-jobs.html',
  styleUrl: './manage-jobs.css'
})
export class ManageJobs implements OnInit {
  private recruiterSvc = inject(RecruiterApiService);
  private authService = inject(AuthService);
  private dialog = inject(MatDialog);
  private snackBar = inject(MatSnackBar);

  jobs: JobResponse[] = [];
  filteredJobs: JobResponse[] = [];
  isLoading = true;
  searchText = '';

  displayedColumns = ['id', 'title', 'companyName', 'location', 'salary', 'createdAt', 'actions'];

  ngOnInit(): void {
    this.loadJobs();
  }

  loadJobs(): void {
    const user = this.authService.currentUserValue;
    const userId = user?.id;

    if (!userId) {
      this.isLoading = false;
      return;
    }

    this.isLoading = true;
    this.recruiterSvc.getJobsByRecruiter(userId, 0, 100).subscribe({
      next: (res) => {
        if (!res) {
          this.isLoading = false;
          return;
        }

        this.jobs = res.content || [];
        this.applyFilter();
        this.isLoading = false;
      },
      error: (err) => { 
        console.error('Failed to load manage-jobs data:', err);
        this.isLoading = false; 
      }
    });
  }

  applyFilter(): void {
    const q = this.searchText.toLowerCase();
    this.filteredJobs = this.jobs.filter(j => 
      j.title.toLowerCase().includes(q) ||
      j.companyName.toLowerCase().includes(q) ||
      j.location.toLowerCase().includes(q)
    );
  }

  viewJob(job: JobResponse): void {
    // We can show a simple dialog using inline template 
    // or just pass data. Let's create an inline component below.
    this.dialog.open(JobDetailDialog, { data: { job }, width: '500px' });
  }

  editJob(job: JobResponse): void {
    const ref = this.dialog.open(EditJobDialog, { data: { job }, width: '600px', disableClose: true });
    ref.afterClosed().subscribe(updated => {
      if (updated) this.loadJobs();
    });
  }

  deleteJob(job: JobResponse): void {
    if (confirm(`Are you sure you want to delete "${job.title}"? This cannot be undone.`)) {
      this.recruiterSvc.deleteJob(job.id).subscribe({
        next: () => {
          this.snackBar.open('Job deleted.', 'Close', { duration: 3000 });
          this.loadJobs();
        },
        error: () => this.snackBar.open('Error deleting job', 'Close', { duration: 3000 })
      });
    }
  }
}

// ------ VIEW DETAIL DIALOG STRIP ------
@Component({
  selector: 'app-job-detail-dialog',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title class="violet-title">{{ data.job.title }}</h2>
    <mat-dialog-content>
      <div style="display:flex; flex-direction:column; gap:8px;">
        <p><strong>Company:</strong> {{ data.job.companyName }}</p>
        <p><strong>Location:</strong> {{ data.job.location }}</p>
        <p><strong>Salary:</strong> $\{{ data.job.salary | number }}</p>
        <p><strong>Experience:</strong> {{ data.job.experience }} years</p>
        <p><strong>Posted On:</strong> {{ data.job.createdAt | date:'medium' }}</p>
        <hr style="border:none; border-top:1px solid #E2E8F0; margin: 10px 0;">
        <p><strong>Description:</strong></p>
        <p style="white-space: pre-wrap; font-size:0.875rem; color:#475569;">{{ data.job.description }}</p>
      </div>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Close</button>
    </mat-dialog-actions>
  `,
  styles: [`.violet-title { color: #4F46E5; font-weight: 700; font-size: 1.25rem; }`]
})
export class JobDetailDialog {
  constructor(@Inject(MAT_DIALOG_DATA) public data: { job: JobResponse }) {}
}
