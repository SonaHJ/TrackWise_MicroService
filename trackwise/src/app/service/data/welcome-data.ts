import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface HelloWorld {
  welcomeMsg: string,
  name: string;
}

@Injectable({ providedIn: 'root' })
export class WelcomeData {
  constructor(private http: HttpClient) {}

  executeHelloWorld() {
    return this.http.get<HelloWorld>('http://localhost:8080/trackwises/hello');
  }
  executeHelloWorldPath(name: String) {
    return this.http.get<HelloWorld>(`http://localhost:8080/trackwises/hello/${name}`);
  }
}
