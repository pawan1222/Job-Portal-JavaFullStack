import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, FormGroup } from '@angular/forms';
import { SeekerJobService } from '../../../core/services/seeker/seeker-job.service';
import { AuthService } from '../../../core/services/auth/auth.service';
import { JobResponse } from '../../../core/models/seeker.models';
import { ApplyDialog } from './apply-dialog';

@Component({
  selector: 'app-browse-jobs',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, ApplyDialog],
  templateUrl: './browse-jobs.html',
  styleUrl: './browse-jobs.css'
})
export class BrowseJobs implements OnInit {
  private seekerSvc = inject(SeekerJobService);
  private authService = inject(AuthService);
  private fb = inject(FormBuilder);

  jobs: JobResponse[] = [];
  isLoading = true;
  totalJobs = 0;
  filterForm!: FormGroup;
  showFilter = false;

  // Pagination
  currentPage = 0;
  pageSize = 8; // Grid layout 4x2 works well with 8
  totalPages = 0;

  appliedJobIds = new Set<number>();

  // Selected job for detail view
  selectedJob: JobResponse | null = null;
  showDetail = false;

  // Apply dialog
  showApplyDialog = false;
  applyingJob: JobResponse | null = null;

  ngOnInit(): void {
    this.filterForm = this.fb.group({
      title: [''], location: [''], companyName: [''],
      minSalary: [null], maxSalary: [null],
      minExperience: [null], maxExperience: [null]
    });
    this.loadJobs();
    this.loadApplications();
  }

  loadApplications(): void {
    const user = this.authService.currentUserValue;
    if (user && user.id) {
      this.seekerSvc.getMyApplications(user.id).subscribe({
        next: (apps) => {
          this.appliedJobIds = new Set(apps.map(a => a.jobId));
        }
      });
    }
  }

  loadJobs(): void {
    this.isLoading = true;
    this.seekerSvc.getAllJobs(this.currentPage, this.pageSize).subscribe({
      next: (res) => {
        this.jobs = res.content || [];
        this.totalJobs = res.totalElements || 0;
        this.totalPages = res.totalPages || 0;
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  searchJobs(): void {
    const filter = this.filterForm.value;
    const hasFilter = Object.values(filter).some(v => v !== null && v !== '');
    if (!hasFilter) { 
      this.currentPage = 0;
      this.loadJobs(); 
      return; 
    }

    this.isLoading = true;
    this.seekerSvc.searchJobs(filter, this.currentPage, this.pageSize).subscribe({
      next: (res) => {
        this.jobs = res.content || [];
        this.totalJobs = res.totalElements || 0;
        this.totalPages = res.totalPages || 0;
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  prevPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadJobs();
    }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadJobs();
    }
  }

  clearFilter(): void { 
    this.filterForm.reset(); 
    this.currentPage = 0;
    this.loadJobs(); 
  }

  openDetail(job: JobResponse): void { this.selectedJob = job; this.showDetail = true; }
  closeDetail(): void { this.showDetail = false; this.selectedJob = null; }

  openApply(job: JobResponse): void { this.applyingJob = job; this.showApplyDialog = true; this.showDetail = false; }
  closeApply(): void { this.showApplyDialog = false; this.applyingJob = null; }
}
