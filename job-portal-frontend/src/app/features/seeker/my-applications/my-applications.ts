import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { SeekerJobService } from '../../../core/services/seeker/seeker-job.service';
import { AuthService } from '../../../core/services/auth/auth.service';
import { ApplicationResponse } from '../../../core/models/seeker.models';

@Component({
  selector: 'app-my-applications',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './my-applications.html',
  styleUrl: './my-applications.css'
})
export class MyApplications implements OnInit {
  private seekerSvc = inject(SeekerJobService);
  private authService = inject(AuthService);

  allApps: ApplicationResponse[] = [];
  filtered: ApplicationResponse[] = [];
  paged: ApplicationResponse[] = []; // Current page items
  isLoading = true;
  searchText = '';
  filterStatus = '';

  // Pagination
  currentPage = 0;
  pageSize = 8;
  totalPages = 0;

  // Detail dialog
  showDetail = false;
  viewingApp: ApplicationResponse | null = null;

  ngOnInit(): void {
    const user = this.authService.currentUserValue;
    const userId = user?.id || 0;
    this.seekerSvc.getMyApplications(userId).subscribe({
      next: (apps) => {
        this.allApps = apps || [];
        this.applyFilter();
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  applyFilter(): void {
    const q = this.searchText.toLowerCase();
    this.filtered = this.allApps.filter(a => {
      const matchText = !q ||
        (a.jobTitle || '').toLowerCase().includes(q) ||
        (a.company || '').toLowerCase().includes(q);
      const matchStatus = !this.filterStatus || a.status === this.filterStatus;
      return matchText && matchStatus;
    });
    
    this.totalPages = Math.ceil(this.filtered.length / this.pageSize);
    this.currentPage = 0; // Reset to page 1 on filter change
    this.updatePagedItems();
  }

  updatePagedItems(): void {
    const start = this.currentPage * this.pageSize;
    const end = start + this.pageSize;
    this.paged = this.filtered.slice(start, end);
  }

  prevPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.updatePagedItems();
    }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.updatePagedItems();
    }
  }

  getStatusClass(status: string): string {
    const m: Record<string, string> = {
      APPLIED: 'badge-pending', UNDER_REVIEW: 'badge-reviewing',
      SHORTLISTED: 'badge-hired', REJECTED: 'badge-rejected'
    };
    return m[status] || '';
  }

  openDetail(app: ApplicationResponse): void { this.viewingApp = app; this.showDetail = true; }
  closeDetail(): void { this.showDetail = false; this.viewingApp = null; }
}
