import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { LoginRequest, Loginservice } from '../service/loginservice';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../service/authentication/authservice';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule,
    FormsModule, RouterModule
  ],
  templateUrl: './login.html',
  styleUrls: ['./login.css']
})
export class Login implements OnInit {

  loginRequest: LoginRequest = {
    username: '',
    password: ''
  };

  errormsg = 'Invalid Credentials';
  isInvalidLogin = false;

  constructor(
    private router: Router,
    private loginservice: Loginservice,
    private authService : AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {}

  handleLogin(): void {
    console.log('Attempting login');
    this.loginservice.loginUser(this.loginRequest).subscribe({
      next: (response) => {
        console.log('Login successful:', response);
        this.authService.setToken(response);
        sessionStorage.setItem('jwtToken', response);
        this.isInvalidLogin = false;
        this.cdr.detectChanges(); 
        this.router.navigate(['/task']);
      },
      error: () => {
        this.isInvalidLogin = true;
        this.errormsg = 'Invalid username or password.';
        this.cdr.detectChanges(); 
      }
    });
  }
}
