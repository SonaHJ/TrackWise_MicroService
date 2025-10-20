import { Injectable, Inject, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';

@Injectable({
  providedIn: 'root'
})
export class HardcodedAuthentication {

  constructor(@Inject(PLATFORM_ID) private platformId: Object) {}

  authenticate(username: string, password: string): boolean {
    if (isPlatformBrowser(this.platformId)) {
      if (username === 'sona' && password === 'pass') {
        sessionStorage.setItem('authenticatedUser', username);
        return true;
      }
    }
    return false;
  }

  isUserLoggedIn(): boolean {
    if (isPlatformBrowser(this.platformId)) {
      const user = sessionStorage.getItem('jwt');
      return user !== null;
    }
    return false;
  }

  logout(): void {
    if (isPlatformBrowser(this.platformId)) {
      sessionStorage.removeItem('jwt');
    }
  }
}
