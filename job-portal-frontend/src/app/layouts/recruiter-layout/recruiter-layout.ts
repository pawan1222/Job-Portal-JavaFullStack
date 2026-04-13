import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth/auth.service';

@Component({
  selector: 'app-recruiter-layout',
  standalone: true,
  imports: [CommonModule, RouterModule, RouterLink, RouterLinkActive],
  templateUrl: './recruiter-layout.html',
  styleUrl: './recruiter-layout.css'
})
export class RecruiterLayout implements OnInit {
  private authService = inject(AuthService);
  private router = inject(Router);

  userName = '';
  userEmail = '';
  sidebarOpen = true;

  navItems = [
    { icon: '📊', label: 'Dashboard', route: '/recruiter/home' },
    { icon: '➕', label: 'Post Job', route: '/recruiter/post-job' },
    { icon: '💼', label: 'Manage Jobs', route: '/recruiter/manage-jobs' },
    { icon: '📋', label: 'Manage Applicants', route: '/recruiter/applications' },
    { icon: '👤', label: 'Profile', route: '/recruiter/profile' },
  ];

  ngOnInit(): void {
    const user = this.authService.currentUserValue;
    this.userName = user?.name || user?.email?.split('@')[0] || 'Recruiter';
    this.userEmail = user?.email || '';
  }

  toggleSidebar(): void { this.sidebarOpen = !this.sidebarOpen; }

  showLogoutDialog = false;

  confirmLogout(): void {
    this.showLogoutDialog = true;
  }

  cancelLogout(): void {
    this.showLogoutDialog = false;
  }

  executeLogout(): void {
    this.authService.logout();
    this.router.navigate(['/auth/login']);
  }
}
