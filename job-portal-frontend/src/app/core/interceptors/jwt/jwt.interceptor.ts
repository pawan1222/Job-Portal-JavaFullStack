import { HttpInterceptorFn } from '@angular/common/http';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const storedUser = localStorage.getItem('currentUser');
  
  if (storedUser) {
    try {
      const user = JSON.parse(storedUser);
      if (user && user.token) {
        req = req.clone({
          setHeaders: {
            Authorization: `Bearer ${user.token}`,
            'X-User-Id': user.id?.toString() || '',
            'X-User-Role': user.role || ''
          }
        });
      }
    } catch (err) {
      // Ignore parse errors
    }
  }
  return next(req);
};
