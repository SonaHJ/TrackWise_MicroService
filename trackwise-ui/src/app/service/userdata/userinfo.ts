import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class Userinfo {
  constructor(private http: HttpClient) {

  }

  getAllUsers() {
    return this.http.get<Users[]>(`${environment.apiUrl}/users`);
  }

  getUserBasedOnId(id: number) {
    return this.http.get<Users>(`${environment.apiUrl}/users/${id}`);
  }
}

export interface Users {
  id: string;
  username: string;
  email: string;
}
