import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

import { RecruiterApiService } from '../../../core/services/recruiter/recruiter-api.service';
import { AuthService } from '../../../core/services/auth/auth.service';

@Component({
  selector: 'app-post-job',
  standalone: true,
  imports: [
    CommonModule, 
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatSnackBarModule
  ],
  templateUrl: './post-job.html',
  styleUrl: './post-job.css'
})
export class PostJob {
  private fb = inject(FormBuilder);
  private recruiterSvc = inject(RecruiterApiService);
  private authService = inject(AuthService);
  private router = inject(Router);
  private snackBar = inject(MatSnackBar);

  postForm: FormGroup;
  isSubmitting = false;

  constructor() {
    const user = this.authService.currentUserValue;
    this.postForm = this.fb.group({
      title: ['', [Validators.required, Validators.maxLength(100)]],
      companyName: ['', [Validators.required, Validators.maxLength(100)]],
      location: ['', [Validators.required]],
      salary: [null, [Validators.required, Validators.min(0)]],
      experience: [null, [Validators.required, Validators.min(0)]],
      recruiterEmail: [user?.email || '', [Validators.required, Validators.pattern('^[a-zA-Z0-9._%+-]+@gmail\\.com$')]],
      description: ['', [Validators.required, Validators.minLength(20)]]
    });
  }

  onSubmit(): void {
    if (this.postForm.invalid) {
      this.postForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;
    this.recruiterSvc.createJob(this.postForm.value).subscribe({
      next: () => {
        this.isSubmitting = false;
        this.snackBar.open('Job posted successfully! 🎉', 'Close', { duration: 3000, panelClass: ['success-snackbar'] });
        this.router.navigate(['/recruiter/manage-jobs']);
      },
      error: (err) => {
        this.isSubmitting = false;
        const msg = err.error?.message || 'Failed to post job. Please try again.';
        this.snackBar.open(msg, 'Close', { duration: 4000, panelClass: ['error-snackbar'] });
      }
    });
  }

  onReset(): void {
    this.postForm.reset({
      recruiterEmail: this.authService.currentUserValue?.email || ''
    });
  }
}
