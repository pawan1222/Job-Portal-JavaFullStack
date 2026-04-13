import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AdminApiService } from '../../../core/services/admin/admin-api.service';
import { AdminUser } from '../../../core/models/admin.models';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-admin-users',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './users.html',
  styleUrl: './users.css'
})
export class AdminUsers implements OnInit {
  allUsers: AdminUser[] = [];
  filtered: AdminUser[] = [];
  isLoading = true;
  searchEmail = '';
  filterRole = '';
  toast = '';

  // View dialog
  showViewDialog = false;
  viewingUser: AdminUser | null = null;

  // Confirm delete dialog
  showDeleteDialog = false;
  deletingUserId: number | null = null;

  // Pagination
  currentPage = 0;
  pageSize = 8;
  totalPages = 0;
  totalElements = 0;

  constructor(private adminApi: AdminApiService, private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      if (params['role']) {
        this.filterRole = params['role'];
      }
      this.loadUsers();
    });
  }

  loadUsers(): void {
    this.isLoading = true;
    this.adminApi.getAllUsers(this.currentPage, this.pageSize).subscribe({
      next: (res) => {
        this.allUsers = res.content || [];
        this.totalPages = res.totalPages || 0;
        this.totalElements = res.totalElements || 0;
        this.applyFilter();
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; this.showToast('Failed to load users'); }
    });
  }

  applyFilter(): void {
    this.filtered = this.allUsers.filter(u => {
      const matchEmail = !this.searchEmail || u.email.toLowerCase().includes(this.searchEmail.toLowerCase());
      const matchRole  = !this.filterRole  || u.role === this.filterRole;
      return matchEmail && matchRole;
    });
  }

  prevPage(): void {
    if (this.currentPage > 0) { this.currentPage--; this.loadUsers(); }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) { this.currentPage++; this.loadUsers(); }
  }

  openView(user: AdminUser): void { this.viewingUser = user; this.showViewDialog = true; }
  closeView(): void { this.showViewDialog = false; this.viewingUser = null; }

  confirmDelete(id: number): void { this.deletingUserId = id; this.showDeleteDialog = true; }

  executeDelete(): void {
    if (!this.deletingUserId) return;
    this.adminApi.deleteUser(this.deletingUserId).subscribe({
      next: () => { this.showDeleteDialog = false; this.deletingUserId = null; this.loadUsers(); this.showToast('User deleted!'); },
      error: () => { this.showToast('Failed to delete user'); }
    });
  }

  showToast(msg: string): void {
    this.toast = msg;
    setTimeout(() => this.toast = '', 3000);
  }
}

