import { Injectable, NgZone } from '@angular/core';

declare const google: any;

@Injectable({ providedIn: 'root' })
export class Googleauth {
  private tokenClient: any;
  public accessToken: string | null = null;

  constructor(private ngZone: NgZone) {}

  initialize() {
    this.tokenClient = google.accounts.oauth2.initTokenClient({
      client_id: '1064895005853-7bdb97n44lt74pm867mgtvhdjcc59a9f.apps.googleusercontent.com',
      scope: 'https://www.googleapis.com/auth/calendar.events',
      callback: (tokenResponse: any) => {
        this.ngZone.run(() => {
          this.accessToken = tokenResponse.access_token;
          console.log('Google Access Token:', this.accessToken);
        });
      },
    });
  }

  requestAccessToken() {
    if (this.tokenClient) {
      this.tokenClient.requestAccessToken();
    } else {
      console.error('Google API not initialized.');
    }
  }
}
