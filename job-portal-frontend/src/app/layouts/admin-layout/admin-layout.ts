import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth/auth.service';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [CommonModule, RouterModule, RouterLink, RouterLinkActive],
  templateUrl: './admin-layout.html',
  styleUrl: './admin-layout.css'
})
export class AdminLayout implements OnInit {
  private authService = inject(AuthService);
  private router = inject(Router);

  adminName = '';
  adminEmail = '';
  sidebarOpen = true;

  navItems = [
    { icon: '📊', label: 'Dashboard',    route: '/admin/dashboard' },
    { icon: '👥', label: 'Users',         route: '/admin/users' },
    { icon: '💼', label: 'Jobs',          route: '/admin/jobs' },
    { icon: '📄', label: 'Applications',  route: '/admin/applications' },
    { icon: '👤', label: 'Profile',       route: '/admin/profile' },
  ];

  ngOnInit(): void {
    const user = this.authService.currentUserValue;
    this.adminName  = user?.name || user?.email?.split('@')[0] || 'Admin';
    this.adminEmail = user?.email || '';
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
