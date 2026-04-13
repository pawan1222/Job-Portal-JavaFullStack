import { Component, Inject, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { RecruiterApiService } from '../../core/services/recruiter/recruiter-api.service';
import { ApplicationResponse } from '../../core/models/recruiter.models';

/**
 * PREMIUM DIALOG STYLES
 */
const PREMIUM_DIALOG_STYLES = `
  @keyframes slideUp { from { transform: translateY(20px); opacity: 0; } to { transform: translateY(0); opacity: 1; } }
  .premium-wrapper { animation: slideUp 0.4s cubic-bezier(0.4, 0, 0.2, 1); border-radius: 24px; overflow: hidden; background: white; }
  .premium-header { padding: 32px 24px 20px; position: relative; border-bottom: 1.5px solid #F1F5F9; }
  .header-gradient { position: absolute; top: 0; left: 0; right: 0; height: 6px; }
  .dialog-title { font-size: 1.5rem; font-weight: 800; color: #0F172A; letter-spacing: -0.05em; margin: 0; text-align: center; }
  .dialog-subtitle { font-size: 0.8125rem; font-weight: 600; color: #64748B; margin-top: 4px; text-align: center; }
  
  .premium-body { padding: 24px !important; margin: 0 !important; }
  .flex-col { display: flex; flex-direction: column; gap: 20px; }
  .w-full { width: 100%; }
  
  .premium-actions { padding: 16px 24px 24px !important; display: flex; gap: 12px; justify-content: flex-end; }
  .btn-pill { border-radius: 12px !important; padding: 0 24px !important; font-weight: 700 !important; height: 48px !important; }
  .btn-cancel { color: #64748B !important; font-size: 0.875rem; }
  
  /* Input Refinements */
  ::ng-deep .mat-mdc-text-field-wrapper { background: #F8FAFC !important; border-radius: 12px !important; border: 1px solid #E2E8F0 !important; transition: all 0.2s !important; }
  ::ng-deep .mat-mdc-form-field-focus-overlay { background: transparent !important; }
  ::ng-deep .mat-mdc-form-field.mat-focused .mat-mdc-text-field-wrapper { border-color: #6366F1 !important; box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.08) !important; background: white !important; }
  ::ng-deep .mat-mdc-form-field-icon-prefix mat-icon { color: #94A3B8; margin-right: 8px; }

  /* Pro Scheduler Specialties */
  .logistics-card { background: #F1F5F9; border-radius: 16px; padding: 20px; display: flex; flex-direction: column; gap: 16px; border: 1px solid #E2E8F0; }
  .section-tag { font-size: 0.625rem; font-weight: 800; color: #64748B; text-transform: uppercase; letter-spacing: 0.1em; margin-bottom: 4px; }
  .pro-scheduler .mat-mdc-form-field-hint { color: #94A3B8; font-size: 0.75rem; }

  /* Compact Pro Mode */
  .premium-header-compact { padding: 16px 20px 10px; border-bottom: 1.5px solid #F1F5F9; }
  .premium-body-compact { padding: 16px 20px !important; margin: 0 !important; }
  .dialog-subtitle-compact { font-size: 0.75rem; color: #64748B; text-align: center; margin: 0; }
  .flex-col-compact { display: flex; flex-direction: column; gap: 8px; }
  .logistics-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
  .premium-actions-compact { padding: 12px 20px 16px !important; display: flex; gap: 8px; justify-content: flex-end; }
  .btn-pill-sm { border-radius: 10px !important; padding: 0 16px !important; font-weight: 700 !important; height: 38px !important; font-size: 0.8125rem !important; }
`;

// --- 1. APPLICATION DETAIL DIALOG ---
@Component({
  selector: 'app-application-detail-dialog',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatButtonModule, MatIconModule],
  template: `
    <div class="premium-wrapper">
      <div class="header-gradient" style="background: linear-gradient(90deg, #6366F1, #A855F7);"></div>
      <div class="premium-header">
        <h2 class="dialog-title">Application Summary</h2>
        <p class="dialog-subtitle">Full candidate record analysis</p>
      </div>

      <mat-dialog-content class="premium-body">
        <div class="info-grid">
          <div class="info-box">
            <mat-icon>person_outline</mat-icon>
            <div>
              <span class="lbl">Candidate</span>
              <span class="val">{{ data.app.applicantEmail }}</span>
            </div>
          </div>
          <div class="info-box">
            <mat-icon>work_outline</mat-icon>
            <div>
              <span class="lbl">Job Posting</span>
              <span class="val">{{ data.app.jobTitle | slice:0:22 }}...</span>
            </div>
          </div>
          <div class="info-box">
            <mat-icon>update</mat-icon>
            <div>
              <span class="lbl">Status</span>
              <span class="status-chip" [attr.data-status]="data.app.status">{{ data.app.status }}</span>
            </div>
          </div>
          <div class="info-box" *ngIf="data.app.resumeUrl">
            <a [href]="data.app.resumeUrl" target="_blank" class="resume-link">
              <mat-icon>picture_as_pdf</mat-icon>
              <span>Review Resume PDF</span>
            </a>
          </div>
        </div>
      </mat-dialog-content>

      <mat-dialog-actions class="premium-actions">
        <button mat-flat-button class="btn-pill" style="background:#F1F5F9; color:#475569;" mat-dialog-close>Close Summary</button>
      </mat-dialog-actions>
    </div>
  `,
  styles: [PREMIUM_DIALOG_STYLES + `
    .info-grid { display: grid; gap: 16px; }
    .info-box { display: flex; align-items: flex-start; gap: 14px; padding: 16px; background: #F8FAFC; border-radius: 16px; }
    .info-box mat-icon { color: #64748B; font-size: 1.25rem; }
    .lbl { display: block; font-size: 0.6875rem; font-weight: 800; color: #94A3B8; text-transform: uppercase; letter-spacing: 0.05em; }
    .val { display: block; font-size: 0.9375rem; font-weight: 600; color: #1E293B; margin-top: 2px; }
    
    .status-chip { 
      display: inline-block; padding: 4px 10px; border-radius: 8px; font-size: 0.75rem; font-weight: 800; background: #E2E8F0; color: #475569;
    }
    .status-chip[data-status="SHORTLISTED"] { background: #DCFCE7; color: #166534; }
    .status-chip[data-status="REJECTED"] { background: #FEE2E2; color: #991B1B; }
    
    .resume-link { 
      display: flex; align-items: center; justify-content: center; width: 100%; gap: 10px; padding: 14px; 
      background: #EEF2FF; border: 1.5px solid #C7D2FE; border-radius: 12px; color: #4338CA;
      font-weight: 700; text-decoration: none; font-size: 0.875rem; transition: background 0.2s;
    }
    .resume-link:hover { background: #E0E7FF; }
  `]
})
export class ApplicationDetailDialog {
  constructor(@Inject(MAT_DIALOG_DATA) public data: { app: ApplicationResponse }) {}
}

// --- 2. SCHEDULE INTERVIEW DIALOG ---
@Component({
  selector: 'app-schedule-interview-dialog',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatIconModule],
  template: `
    <div class="premium-wrapper pro-scheduler compact-pro">
      <div class="header-gradient" style="background: linear-gradient(90deg, #4F46E5, #7C3AED);"></div>
      <div class="premium-header-compact">
        <h2 class="dialog-title">Schedule Interview</h2>
        <p class="dialog-subtitle-compact">{{ data.app.applicantEmail }}</p>
      </div>

      <mat-dialog-content class="premium-body-compact">
        <form [formGroup]="form" class="flex-col-compact">
          <div class="logistics-grid">
            <mat-form-field appearance="outline" class="w-full">
              <mat-icon matPrefix>calendar_month</mat-icon>
              <mat-label>Date & Time</mat-label>
              <input matInput type="datetime-local" formControlName="interviewDateTime">
            </mat-form-field>

            <mat-form-field appearance="outline" class="w-full">
              <mat-icon matPrefix>videocam</mat-icon>
              <mat-label>Meeting Link</mat-label>
              <input matInput formControlName="interviewLink">
            </mat-form-field>
          </div>

          <mat-form-field appearance="outline" class="w-full">
            <mat-icon matPrefix>alternate_email</mat-icon>
            <mat-label>Message (Optional)</mat-label>
            <textarea matInput formControlName="interviewMessage" rows="1"></textarea>
          </mat-form-field>
        </form>
      </mat-dialog-content>

      <mat-dialog-actions class="premium-actions-compact">
        <button mat-button (click)="onCancel()" class="btn-pill-sm btn-cancel">Discard</button>
        <button mat-flat-button class="btn-pill-sm" style="background:#4F46E5; color:white;" (click)="onSchedule()" [disabled]="form.invalid || isSubmitting">
          {{ isSubmitting ? '...' : 'Schedule & Notify' }}
        </button>
      </mat-dialog-actions>
    </div>
  `,
  styles: [PREMIUM_DIALOG_STYLES]
})
export class ScheduleInterviewDialog {
  private fb = inject(FormBuilder);
  private recruiterSvc = inject(RecruiterApiService);
  private dialogRef = inject(MatDialogRef<ScheduleInterviewDialog>);
  
  form: FormGroup;
  isSubmitting = false;

  constructor(@Inject(MAT_DIALOG_DATA) public data: { app: ApplicationResponse }) {
    this.form = this.fb.group({
      interviewLink: ['', [Validators.required]],
      interviewDateTime: ['', [Validators.required]],
      interviewMessage: ['']
    });
  }

  onCancel(): void { this.dialogRef.close(false); }

  onSchedule(): void {
    if (this.form.invalid) return;
    this.isSubmitting = true;
    this.recruiterSvc.scheduleInterview({
      applicationId: this.data.app.id,
      ...this.form.value
    }).subscribe({
      next: () => this.dialogRef.close(true),
      error: () => this.isSubmitting = false
    });
  }
}

// --- 3. OFFER CANDIDATE DIALOG ---
@Component({
  selector: 'app-offer-candidate-dialog',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatIconModule],
  template: `
    <div class="premium-wrapper">
      <div class="header-gradient" style="background: linear-gradient(90deg, #10B981, #34D399);"></div>
      <div class="premium-header">
        <h2 class="dialog-title">Send Job Offer</h2>
        <p class="dialog-subtitle">{{ data.app.applicantEmail }}</p>
      </div>

      <mat-dialog-content class="premium-body">
        <form [formGroup]="form" class="flex-col">
          <mat-form-field appearance="outline" class="w-full">
            <mat-icon matPrefix>history_edu</mat-icon>
            <mat-label>Offer Message</mat-label>
            <textarea matInput formControlName="offerMessage" rows="3" placeholder=""></textarea>
          </mat-form-field>

          <div class="offer-upload" [class.has-file]="!!selectedFile">
            <mat-icon>{{ selectedFile ? 'task_alt' : 'cloud_upload' }}</mat-icon>
            <div class="file-info">
               <span class="file-lbl">{{ selectedFile ? 'Document Ready' : 'Offer Letter PDF' }}</span>
               <span class="file-name">{{ selectedFile ? selectedFile.name : 'Select file to attach' }}</span>
            </div>
            <input type="file" (change)="onFileChange($event)" accept="application/pdf" class="file-trigger">
          </div>
        </form>
      </mat-dialog-content>

      <mat-dialog-actions class="premium-actions">
        <button mat-button (click)="onCancel()" class="btn-pill btn-cancel">Cancel</button>
        <button mat-flat-button class="btn-pill" style="background:#10B981; color:white;" (click)="onOffer()" [disabled]="form.invalid || !selectedFile || isSubmitting">
          {{ isSubmitting ? '...' : '🚀 Release Offer' }}
        </button>
      </mat-dialog-actions>
    </div>
  `,
  styles: [PREMIUM_DIALOG_STYLES + `
    .offer-upload { 
      display: flex; align-items: center; gap: 20px; padding: 20px; 
      background: #F8FAFC; border: 2px dashed #CBD5E1; border-radius: 16px;
      position: relative; transition: all 0.3s;
    }
    .offer-upload.has-file { background: #F0FDF4; border-color: #4ADE80; box-shadow: 0 4px 12px rgba(16, 185, 129, 0.1); }
    .offer-upload mat-icon { font-size: 2rem; color: #94A3B8; }
    .offer-upload.has-file mat-icon { color: #10B981; }
    .file-info { display: flex; flex-direction: column; }
    .file-lbl { font-size: 0.625rem; font-weight: 800; color: #94A3B8; text-transform: uppercase; letter-spacing: 0.1em; }
    .file-name { font-size: 0.8125rem; font-weight: 600; color: #475569; }
    .file-trigger { position: absolute; top: 0; left: 0; width: 100%; height: 100%; opacity: 0; cursor: pointer; }
  `]
})
export class OfferCandidateDialog {
  private fb = inject(FormBuilder);
  private recruiterSvc = inject(RecruiterApiService);
  private dialogRef = inject(MatDialogRef<OfferCandidateDialog>);
  
  form: FormGroup;
  selectedFile: File | null = null;
  isSubmitting = false;

  constructor(@Inject(MAT_DIALOG_DATA) public data: { app: ApplicationResponse }) {
    this.form = this.fb.group({
      offerMessage: ['', [Validators.required]]
    });
  }

  onFileChange(event: any): void {
    const file = event.target.files[0];
    if (file) this.selectedFile = file;
  }

  onCancel(): void { this.dialogRef.close(false); }

  onOffer(): void {
    if (this.form.invalid || !this.selectedFile) return;
    this.isSubmitting = true;
    this.recruiterSvc.offerCandidate(
      this.data.app.id, 
      this.form.value.offerMessage, 
      this.selectedFile
    ).subscribe({
      next: () => this.dialogRef.close(true),
      error: () => this.isSubmitting = false
    });
  }
}

// --- 4. REJECT CANDIDATE DIALOG ---
@Component({
  selector: 'app-reject-candidate-dialog',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatIconModule],
  template: `
    <div class="premium-wrapper">
      <div class="header-gradient" style="background: linear-gradient(90deg, #F43F5E, #FB7185);"></div>
      <div class="premium-header">
        <h2 class="dialog-title" style="color:#DC2626;">Reject Application</h2>
        <p class="dialog-subtitle">{{ data.app.applicantEmail }}</p>
      </div>

      <mat-dialog-content class="premium-body">
        <form class="flex-col">
          <div class="rejection-notice">
            <mat-icon>running_with_errors</mat-icon>
            <p>Once confirmed, the applicant will be notified of their rejection.</p>
          </div>
          
          <mat-form-field appearance="outline" class="w-full">
            <mat-icon matPrefix>feedback</mat-icon>
            <mat-label>Feedback Reason</mat-label>
            <textarea matInput [(ngModel)]="rejectionMessage" [ngModelOptions]="{standalone: true}" rows="3" placeholder=""></textarea>
          </mat-form-field>
        </form>
      </mat-dialog-content>

      <mat-dialog-actions class="premium-actions">
        <button mat-button (click)="onCancel()" class="btn-pill btn-cancel">Stay Active</button>
        <button mat-flat-button class="btn-pill" style="background:#DC2626; color:white;" (click)="onReject()" [disabled]="isSubmitting">
          {{ isSubmitting ? '...' : 'Confirm Reject' }}
        </button>
      </mat-dialog-actions>
    </div>
  `,
  styles: [PREMIUM_DIALOG_STYLES + `
     .rejection-notice { display: flex; align-items: center; gap: 12px; padding: 14px; background: #FFF1F2; border-radius: 12px; }
     .rejection-notice mat-icon { color: #E11D48; }
     .rejection-notice p { font-size: 0.8125rem; font-weight: 500; color: #9F1239; margin: 0; line-height: 1.4; }
  `]
})
export class RejectCandidateDialog {
  private recruiterSvc = inject(RecruiterApiService);
  private dialogRef = inject(MatDialogRef<RejectCandidateDialog>);
  
  rejectionMessage = '';
  isSubmitting = false;

  constructor(@Inject(MAT_DIALOG_DATA) public data: { app: ApplicationResponse }) {}

  onCancel(): void { this.dialogRef.close(false); }

  onReject(): void {
    this.isSubmitting = true;
    this.recruiterSvc.rejectCandidate({
      applicationId: this.data.app.id,
      rejectionMessage: this.rejectionMessage
    }).subscribe({
      next: () => this.dialogRef.close(true),
      error: () => this.isSubmitting = false
    });
  }
}

// --- 5. UPDATE STATUS DIALOG ---
@Component({
  selector: 'app-update-status-dialog',
  standalone: true,
  imports: [CommonModule, FormsModule, MatDialogModule, MatButtonModule, MatIconModule],
  template: `
    <div class="premium-wrapper">
      <div class="header-gradient" style="background: linear-gradient(90deg, #1E293B, #475569);"></div>
      <div class="premium-header">
        <h2 class="dialog-title">Action Summary</h2>
      </div>

      <mat-dialog-content class="premium-body">
        <div class="summary-card">
          <span class="sum-lbl">Current Pipeline Phase</span>
          <div class="sum-status">
            <mat-icon>check_circle</mat-icon>
            {{ data.app.status }}
          </div>
        </div>
      </mat-dialog-content>

      <mat-dialog-actions class="premium-actions">
        <button mat-flat-button class="btn-pill" style="background:#1E293B; color:white; width: 100%;" mat-dialog-close>Close Panel</button>
      </mat-dialog-actions>
    </div>
  `,
  styles: [PREMIUM_DIALOG_STYLES + `
    .summary-card { padding: 20px; background: #F8FAFC; border-radius: 16px; border: 1.5px solid #F1F5F9; }
    .sum-lbl { display: block; font-size: 0.6875rem; font-weight: 800; color: #94A3B8; text-transform: uppercase; letter-spacing: 0.1em; margin-bottom: 8px; }
    .sum-status { display: flex; align-items: center; gap: 10px; font-size: 1rem; font-weight: 700; color: #334155; }
    .sum-status mat-icon { color: #10B981; }
  `]
})
export class UpdateStatusDialog {
  constructor(@Inject(MAT_DIALOG_DATA) public data: { app: ApplicationResponse }) {}
}
