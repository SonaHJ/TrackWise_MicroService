import { Injectable } from '@angular/core';
import { Router } from '@angular/router';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private tokenKey = 'jwtToken';
  private logoutTimer: any;

  constructor(private router: Router) {}

  // Save token and setup auto logout based on expiry
  setToken(token: string): void {
    sessionStorage.setItem(this.tokenKey, token);
    this.setupAutoLogout(token);
  }

  // Get token from session storage
  getToken(): string | null {
    return sessionStorage.getItem(this.tokenKey);
  }

  // Remove token and clear timer
  clearToken(): void {
    sessionStorage.removeItem(this.tokenKey);
    if (this.logoutTimer) {
      clearTimeout(this.logoutTimer);
    }
  }

  // Check if token exists and is valid (not expired)
  isAuthenticated(): boolean {
    const token = this.getToken();
    if (!token) {
      return false;
    }
    const expiry = this.getTokenExpiry(token);
    if (!expiry) {
      return false;
    }
    return expiry > Date.now();
  }

  // Logout method — clears token and redirects to login page
  logout(): void {
    this.clearToken();
    this.router.navigate(['/login']);
  }

  // Decode JWT and get expiry time in ms
  private getTokenExpiry(token: string): number | null {
    try {
      const payloadBase64 = token.split('.')[1];
      const decodedPayload = JSON.parse(atob(payloadBase64));
      // expiry time is in seconds, convert to ms
      return decodedPayload.exp ? decodedPayload.exp * 1000 : null;
    } catch (error) {
      console.error('Failed to decode token', error);
      return null;
    }
  }

  // Setup timeout to clear token on expiry
  private setupAutoLogout(token: string): void {
    const expiryTime = this.getTokenExpiry(token);
    if (!expiryTime) {
      return;
    }

    const now = Date.now();
    const timeout = expiryTime - now;

    if (timeout <= 0) {
      // Token already expired
      this.logout();
      return;
    }

    if (this.logoutTimer) {
      clearTimeout(this.logoutTimer);
    }

    this.logoutTimer = setTimeout(() => {
      this.logout();
    }, timeout);
  }
}
