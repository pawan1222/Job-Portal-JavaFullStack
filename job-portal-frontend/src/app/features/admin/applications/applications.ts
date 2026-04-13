import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminApiService } from '../../../core/services/admin/admin-api.service';
import { AdminApplication } from '../../../core/models/admin.models';

@Component({
  selector: 'app-admin-applications',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './applications.html',
  styleUrl: './applications.css'
})

export class AdminApplications implements OnInit {
  allApps: AdminApplication[] = [];
  filtered: AdminApplication[] = [];
  isLoading = true;
  filterStatus = '';
  toast = '';
  viewingApp: AdminApplication | null = null;
  showViewDialog = false;
  showDeleteDialog = false;
  deletingAppId: number | null = null;

  // Pagination
  currentPage = 0;
  pageSize = 8;
  totalPages = 0;
  totalElements = 0;

  constructor(private adminApi: AdminApiService) {}

  ngOnInit(): void { this.loadApps(); }

  loadApps(): void {
    this.isLoading = true;
    this.adminApi.getAllApplications(this.currentPage, this.pageSize).subscribe({
      next: (res) => {
        this.allApps = res.content || [];
        this.totalPages = res.totalPages || 0;
        this.totalElements = res.totalElements || 0;
        this.applyFilter();
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; this.showToast('Failed to load applications'); }
    });
  }

  applyFilter(): void {
    this.filtered = this.allApps.filter(a =>
      !this.filterStatus || a.status === this.filterStatus
    );
  }

  // Go to previous page
  prevPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadApps();
    }
  }

  // Go to next page
  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadApps();
    }
  }

  getStatusClass(status: string): string {
    const m: Record<string, string> = {
      PENDING: 'badge-pending', REVIEWING: 'badge-reviewing',
      ACCEPTED: 'badge-hired', REJECTED: 'badge-rejected'
    };
    return m[status] || '';
  }

  openView(app: AdminApplication): void { this.viewingApp = app; this.showViewDialog = true; }
  closeView(): void { this.showViewDialog = false; this.viewingApp = null; }

  confirmDelete(id: number): void { this.deletingAppId = id; this.showDeleteDialog = true; }

  executeDelete(): void {
    if (!this.deletingAppId) return;
    this.adminApi.deleteApplication(this.deletingAppId).subscribe({
      next: () => { this.showDeleteDialog = false; this.deletingAppId = null; this.loadApps(); this.showToast('Application deleted!'); },
      error: () => { this.showToast('Failed to delete application'); }
    });
  }

  showToast(msg: string): void { this.toast = msg; setTimeout(() => this.toast = '', 3000); }
}

