import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BasicAuthentication } from '../service/basic-authentication';

@Component({
  selector: 'app-menu',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './menu.html',
  styleUrls: ['./menu.css']
})
export class Menu {

  constructor(public basicAuthentication : BasicAuthentication) {}

}
