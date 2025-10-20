import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Welcome } from './welcome/welcome';
import { Login } from './login/login';
import { ListTask } from './list-task/list-task';
import { Menu } from './menu/menu';
import { Footer } from './footer/footer';
import { Logout } from './logout/logout';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    RouterOutlet, 
    Welcome, 
    Login, 
    ListTask,
    Menu,
    Footer,
    Logout
  ],
  templateUrl: './app.html',
  styleUrls: ['./app.css']  // fix here (styleUrls plural)
})
export class App {
  protected readonly title = signal('trackwisetest');
  protected readonly testmsg = signal('Welcome testing frontend');
}
