import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { AuthService, User } from '../../../core/services/auth/auth.service';

@Component({
  selector: 'app-admin-profile',
  standalone: true,
  imports: [CommonModule, FormsModule, MatSnackBarModule],
  templateUrl: './profile.html',
  styleUrl: './profile.css'
})
export class AdminProfile implements OnInit {
  adminName  = '';
  adminEmail = '';
  adminPhone = '';
  adminRole  = 'ADMIN';
  loginTime  = new Date().toLocaleString();
  adminCreatedAt: string | null = null;
  
  isEditing = false;
  editName  = '';
  editPhone = '';

  // Change Password
  isChangingPassword = false;
  currentPassword    = '';
  newPassword        = '';
  confirmPassword    = '';
  pwdError           = '';
  isSavingPwd        = false;

  constructor(
    private authService: AuthService, 
    private router: Router,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.syncProfile();
  }

  syncProfile(): void {
    const user = this.authService.currentUserValue;
    if (user) {
      this.adminName  = user.name  || user.email.split('@')[0] || 'Administrator';
      this.adminEmail = user.email || '';
      this.adminPhone = user.phone || 'Not provided';
      this.adminCreatedAt = user.createdAt || null;
      
      this.editName = this.adminName;
      this.editPhone = user.phone || '';
    }
  }

  toggleEdit(): void {
    this.isEditing = !this.isEditing;
    if (!this.isEditing) {
      this.syncProfile(); // Reset on cancel
    }
  }

  saveProfile(): void {
    const user = this.authService.currentUserValue;
    if (user) {
      if (!/^[0-9]{10}$/.test(this.editPhone)) {
        this.snackBar.open('Invalid phone number! Must be exactly 10 digits.', 'Close', { duration: 3000 });
        return;
      }

      const updatePayload = {
        name: this.editName,
        phone: this.editPhone,
        email: user.email
      };

      this.authService.updateProfile(updatePayload).subscribe({
        next: () => {
          this.snackBar.open('Profile updated successfully! ✅', 'Close', { duration: 3000 });
          this.syncProfile();
          this.isEditing = false;
        },
        error: (err) => {
          const msg = err.error?.message || 'Failed to update profile. Please try again.';
          this.snackBar.open(msg, 'Close', { duration: 4000 });
        }
      });
    }
  }

  toggleChangePassword(): void {
    this.isChangingPassword = !this.isChangingPassword;
    this.currentPassword = '';
    this.newPassword     = '';
    this.confirmPassword = '';
    this.pwdError        = '';
  }

  savePassword(): void {
    this.pwdError = '';

    if (this.newPassword.length < 6) {
      this.pwdError = 'New password must be at least 6 characters.';
      return;
    }
    if (this.newPassword !== this.confirmPassword) {
      this.pwdError = 'Passwords do not match.';
      return;
    }

    const user = this.authService.currentUserValue;
    if (!user) return;

    this.isSavingPwd = true;
    const payload = {
      email: user.email,
      currentPassword: this.currentPassword,
      password: this.newPassword
    };

    this.authService.updateProfile(payload).subscribe({
      next: () => {
        this.snackBar.open('Password updated successfully! 🔐', 'Close', { duration: 3000 });
        this.isSavingPwd = false;
        this.toggleChangePassword();
      },
      error: (err) => {
        this.isSavingPwd = false;
        this.pwdError = err.error?.message || 'Current password is incorrect.';
      }
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/auth/login']);
  }
}
