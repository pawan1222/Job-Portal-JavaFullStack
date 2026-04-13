import { Routes } from '@angular/router';
import { PublicLayout } from './layouts/public-layout/public-layout';
import { AdminLayout } from './layouts/admin-layout/admin-layout';
import { SeekerLayout } from './layouts/seeker-layout/seeker-layout';
import { RecruiterLayout } from './layouts/recruiter-layout/recruiter-layout';

import { LandingPage } from './features/home/landing-page/landing-page';
import { Login } from './features/auth/login/login';
import { Register } from './features/auth/register/register';

import { AdminDashboard } from './features/admin/dashboard/dashboard';
import { AdminUsers } from './features/admin/users/users';
import { AdminJobs } from './features/admin/jobs/jobs';
import { AdminApplications } from './features/admin/applications/applications';
import { AdminProfile } from './features/admin/profile/profile';

import { SeekerHome } from './features/seeker/home/seeker-home';
import { BrowseJobs } from './features/seeker/browse-jobs/browse-jobs';
import { MyApplications } from './features/seeker/my-applications/my-applications';
import { SeekerProfile } from './features/seeker/profile/seeker-profile';

import { RecruiterHome } from './features/recruiter/home/recruiter-home';
import { PostJob } from './features/recruiter/post-job/post-job';
import { ManageJobs } from './features/recruiter/manage-jobs/manage-jobs';
import { ViewApplicants } from './features/recruiter/view-applicants/view-applicants';
import { RecruiterProfile } from './features/recruiter/profile/recruiter-profile';
import { RecruiterApplications } from './features/recruiter/applications/recruiter-applications';

import { authGuard } from './core/guards/auth/auth.guard';
import { roleGuard } from './core/guards/role/role.guard';

export const routes: Routes = [
  // ===== PUBLIC PORTAL =====
  {
    path: '',
    component: PublicLayout,
    children: [
      { path: '', component: LandingPage, title: 'JobPortal - Find Your Dream Job' },
      { path: 'auth/login', component: Login, title: 'Log In' },
      { path: 'auth/register', component: Register, title: 'Sign Up' }
    ]
  },

  // ===== JOB SEEKER PORTAL (dark sidebar) =====
  {
    path: 'seeker',
    component: SeekerLayout,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['JOB_SEEKER'] },
    children: [
      { path: '', redirectTo: 'home', pathMatch: 'full' },
      { path: 'home',         component: SeekerHome,        title: 'Seeker - Dashboard' },
      { path: 'jobs',         component: BrowseJobs,         title: 'Seeker - Browse Jobs' },
      { path: 'applications', component: MyApplications,     title: 'Seeker - My Applications' },
      { path: 'profile',      component: SeekerProfile,      title: 'Seeker - Profile' },
    ]
  },

  // ===== RECRUITER PORTAL (dark sidebar) =====
  {
    path: 'recruiter',
    component: RecruiterLayout,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['RECRUITER'] },
    children: [
      { path: '', redirectTo: 'home', pathMatch: 'full' },
      { path: 'home',                    component: RecruiterHome,         title: 'Recruiter - Hub' },
      { path: 'post-job',                component: PostJob,               title: 'Recruiter - Post Job' },
      { path: 'manage-jobs',             component: ManageJobs,            title: 'Recruiter - Manage Jobs' },
      { path: 'jobs/:jobId/applicants',  component: ViewApplicants,        title: 'Recruiter - Applicants' },
      { path: 'applications',            component: RecruiterApplications, title: 'Recruiter - Applications' },
      { path: 'profile',                 component: RecruiterProfile,      title: 'Recruiter - Profile' }
    ]
  },

  // ===== ADMIN PORTAL (dark sidebar) =====
  {
    path: 'admin',
    component: AdminLayout,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN'] },
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard',    component: AdminDashboard,    title: 'Admin - Dashboard' },
      { path: 'users',        component: AdminUsers,         title: 'Admin - Users' },
      { path: 'jobs',         component: AdminJobs,          title: 'Admin - Jobs' },
      { path: 'applications', component: AdminApplications,  title: 'Admin - Applications' },
      { path: 'profile',      component: AdminProfile,       title: 'Admin - Profile' },
    ]
  },

  { path: '**', redirectTo: '' }
];
