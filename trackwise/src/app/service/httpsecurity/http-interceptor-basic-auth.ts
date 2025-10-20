import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class HttpInterceptorBasicAuth implements HttpInterceptor {
  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    // List of URLs to exclude from interception
    const excludedUrls = [
      'http://localhost:5555/user/login',
      'http://localhost:5555/user/register',
      'http://localhost:8085/upload'
    ];

    // If the request URL matches any excluded URL, don't attach the token
    if (excludedUrls.some(url => req.url.includes(url))) {
      return next.handle(req);
    }

    // Otherwise, attach JWT token if available
    const jwt = sessionStorage.getItem('jwtToken');
    if (jwt) {
      const cloned = req.clone({
        setHeaders: {
          Authorization: `Bearer ${jwt}`
        }
      });
      return next.handle(cloned);
    }

    return next.handle(req);
  }
}
