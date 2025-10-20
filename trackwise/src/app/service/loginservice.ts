import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class Loginservice {
  constructor(private http: HttpClient) {

  }

  /*loginUser(loginRequest: LoginRequest) {
    return this.http.post<string>(`http://localhost:5555/auth/login`, loginRequest);
  }*/
  loginUser(loginRequest: LoginRequest) {
  return this.http.post<string>(
    `http://localhost:5555/auth/login`,
    loginRequest,
    { responseType: 'text' as 'json' }
  );
}

registerUser(registerRequest: RegisterRequest) {
  return this.http.post<string>(
    `http://localhost:5555/auth/register`,
    registerRequest,
    { responseType: 'text' as 'json' }
  );
}

getCurrentUserProfile() {
    return this.http.get<UserProfile>('http://localhost:5555/users/profile');
  }

}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  email: string;
}

export interface UserProfile {
  id: number
  username: string;
  email: string;
}