import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { WelcomeData } from '../service/data/welcome-data';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-welcome',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './welcome.html',
  styleUrls: ['./welcome.css']
})
export class Welcome implements OnInit {
  welcomeMessage: string = 'Welcome!';
  welcomeUser: string = '';
  loginUser: string = '';

  constructor(
    private route: ActivatedRoute,
    private service: WelcomeData,
    private cd: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loginUser = this.route.snapshot.params['name'];
  }

  getWelcomeMsg(): void {
    this.service.executeHelloWorld().subscribe({
      next: (response: any) => {
        console.log('Received:', response);
        this.welcomeUser = response.name || JSON.stringify(response);
        this.welcomeMessage = response.welcomeMsg
        this.cd.detectChanges();
      },
      error: (error) => {
        console.error('Error:', error);
        this.welcomeUser = 'Error fetching message.';
        this.cd.detectChanges();
      }
    });

    this.service.executeHelloWorldPath(this.loginUser).subscribe({
      next: (response: any) => {
        console.log('Received:', response);
        this.welcomeUser = response.name || JSON.stringify(response);
        this.cd.detectChanges();
      },
      error: (error) => {
        console.error('Error:', error);
        this.welcomeUser = 'Error fetching message.';
        this.cd.detectChanges();
      }
    });
  }
}
