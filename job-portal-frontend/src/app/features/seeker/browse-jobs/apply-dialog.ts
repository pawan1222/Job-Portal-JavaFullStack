import { Component, Input, Output, EventEmitter, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { SeekerJobService } from '../../../core/services/seeker/seeker-job.service';
import { AuthService } from '../../../core/services/auth/auth.service';
import { JobResponse } from '../../../core/models/seeker.models';

@Component({
  selector: 'app-apply-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './apply-dialog.html',
  styleUrl: './apply-dialog.css'
})
export class ApplyDialog {
  @Input() job!: JobResponse;
  @Output() closed = new EventEmitter<void>();

  private seekerSvc = inject(SeekerJobService);
  private authService = inject(AuthService);
  private fb = inject(FormBuilder);

  applyForm: FormGroup = this.fb.group({
    applicantEmail: ['', [Validators.required, Validators.pattern('^[a-zA-Z0-9._%+-]+@gmail\\.com$')]]
  });

  selectedFile: File | null = null;
  selectedFileName = '';
  isLoading = false;
  toast = '';
  toastType = 'success';

  onFileChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.selectedFile = input.files[0];
      this.selectedFileName = this.selectedFile.name;
    }
  }

  onDragOver(e: DragEvent): void { e.preventDefault(); }

  onDrop(e: DragEvent): void {
    e.preventDefault();
    if (e.dataTransfer?.files?.length) {
      this.selectedFile = e.dataTransfer.files[0];
      this.selectedFileName = this.selectedFile.name;
    }
  }

  submit(): void {
    if (this.applyForm.invalid || !this.selectedFile) return;

    const user = this.authService.currentUserValue;
    const fd = new FormData();
    fd.append('file', this.selectedFile);
    fd.append('jobId', String(this.job.id));
    fd.append('applicantEmail', this.applyForm.value.applicantEmail);
    fd.append('jobTitle', this.job.title);
    fd.append('company', this.job.companyName);

    this.isLoading = true;
    this.seekerSvc.applyForJob(fd).subscribe({
      next: () => {
        this.isLoading = false;
        this.showToast('Application submitted successfully! 🎉', 'success');
        setTimeout(() => this.closed.emit(), 1800);
      },
      error: (err) => {
        this.isLoading = false;
        const msg = err.error?.message || 'Failed to submit application.';
        this.showToast(msg, 'error');
      }
    });
  }

  showToast(msg: string, type: string): void {
    this.toast = msg; this.toastType = type;
    setTimeout(() => this.toast = '', 4000);
  }
}
