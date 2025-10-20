import { Injectable, Inject, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';

@Injectable({
  providedIn: 'root'
})
export class BasicAuthentication {

  constructor(@Inject(PLATFORM_ID) private platformId: Object) {}

  authenticate(username: string, password: string): boolean {
    if (isPlatformBrowser(this.platformId)) {
      if (username === 'Sona' && password === 'pass') {
        sessionStorage.setItem('authenticatedUser', username);
        return true;
      }
    }
    return false;
  }

  isUserLoggedIn(): boolean {
    if (isPlatformBrowser(this.platformId)) {
      const user = sessionStorage.getItem('jwtToken');
      return user !== null;
    }
    return false;
  }

  logout(): void {
    if (isPlatformBrowser(this.platformId)) {
      sessionStorage.removeItem('jwtToken');
    }
  }
}
