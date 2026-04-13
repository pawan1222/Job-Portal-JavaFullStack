import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../../services/auth/auth.service';

export const roleGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  
  const user = authService.currentUserValue;
  if (!user) {
    router.navigate(['/auth/login']);
    return false;
  }

  // Expected roles passed in route data, e.g. { data: { roles: ['RECRUITER'] } }
  const expectedRoles: string[] = route.data?.['roles'];

  if (!expectedRoles || expectedRoles.includes(user.role)) {
    return true;
  }

  // Not authorized role
  router.navigate(['/']); // Redirect to home or unauthorized page
  return false;
};
