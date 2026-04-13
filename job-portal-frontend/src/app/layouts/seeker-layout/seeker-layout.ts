import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth/auth.service';

@Component({
  selector: 'app-seeker-layout',
  standalone: true,
  imports: [CommonModule, RouterModule, RouterLink, RouterLinkActive],
  templateUrl: './seeker-layout.html',
  styleUrl: './seeker-layout.css'
})
export class SeekerLayout implements OnInit {
  private authService = inject(AuthService);
  private router = inject(Router);

  userName = '';
  userEmail = '';
  sidebarOpen = true;

  navItems = [
    { icon: '📊', label: 'Dashboard',       route: '/seeker/home' },
    { icon: '🔍', label: 'Browse Jobs',      route: '/seeker/jobs' },
    { icon: '📄', label: 'My Applications',  route: '/seeker/applications' },
    { icon: '👤', label: 'Profile',          route: '/seeker/profile' },
  ];

  ngOnInit(): void {
    const user = this.authService.currentUserValue;
    this.userName  = user?.name || user?.email?.split('@')[0] || 'Job Seeker';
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
