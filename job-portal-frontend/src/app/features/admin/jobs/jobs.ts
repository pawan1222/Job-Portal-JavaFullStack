import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminApiService } from '../../../core/services/admin/admin-api.service';
import { AdminJob } from '../../../core/models/admin.models';

@Component({
  selector: 'app-admin-jobs',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './jobs.html',
  styleUrl: './jobs.css'
})
export class AdminJobs implements OnInit {
  allJobs: AdminJob[] = [];
  filtered: AdminJob[] = [];
  isLoading = true;
  searchText = '';
  toast = '';
  viewingJob: AdminJob | null = null;
  showViewDialog = false;
  showDeleteDialog = false;
  deletingJobId: number | null = null;

  // Pagination
  currentPage = 0;
  pageSize = 8;
  totalPages = 0;
  totalElements = 0;

  constructor(private adminApi: AdminApiService) {}

  ngOnInit(): void { this.loadJobs(); }

  loadJobs(): void {
    this.isLoading = true;
    this.adminApi.getAllJobs(this.currentPage, this.pageSize).subscribe({
      next: (res) => {
        this.allJobs = res.content || [];
        this.totalPages = res.totalPages || 0;
        this.totalElements = res.totalElements || 0;
        this.applyFilter();
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; this.showToast('Failed to load jobs'); }
    });
  }

  applyFilter(): void {
    const q = this.searchText.toLowerCase();
    this.filtered = this.allJobs.filter(j =>
      !q || j.title.toLowerCase().includes(q) || j.companyName.toLowerCase().includes(q)
    );
  }

  prevPage(): void {
    if (this.currentPage > 0) { this.currentPage--; this.loadJobs(); }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) { this.currentPage++; this.loadJobs(); }
  }

  openView(job: AdminJob): void { this.viewingJob = job; this.showViewDialog = true; }
  closeView(): void { this.showViewDialog = false; this.viewingJob = null; }

  confirmDelete(id: number): void { this.deletingJobId = id; this.showDeleteDialog = true; }

  executeDelete(): void {
    if (!this.deletingJobId) return;
    this.adminApi.deleteJob(this.deletingJobId).subscribe({
      next: () => { this.showDeleteDialog = false; this.deletingJobId = null; this.loadJobs(); this.showToast('Job removed!'); },
      error: () => { this.showToast('Failed to delete job'); }
    });
  }

  showToast(msg: string): void { this.toast = msg; setTimeout(() => this.toast = '', 3000); }
}

