import { Component } from '@angular/core';
import { Loginservice, RegisterRequest } from '../service/loginservice';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-registeruser',
  imports: [
    CommonModule,
    FormsModule, 
  ],
  templateUrl: './registeruser.html',
  styleUrl: './registeruser.css'
})
export class Registeruser {

  constructor(
    private router: Router,
    private loginservice: Loginservice
  ) {}
  registerRequest: RegisterRequest = {
    username: '',
    email: '',
    password: ''
  };

  errorMessage = '';
  successMessage = '';

  register(): void {
    console.log('Attempting login');
    this.loginservice.registerUser(this.registerRequest).subscribe({
      next: (response) => {
        console.log('Login successful:', response);
        this.successMessage = response;
        this.errorMessage = '';
        this.router.navigate(['/login']);
      },
      error: (error) => {
        this.errorMessage = error.error || 'Registration failed. Please try again.';
        this.successMessage = '';
      }
    });
  }

}
