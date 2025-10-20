import { Routes } from '@angular/router';
import { Login } from './login/login';
import { Welcome } from './welcome/welcome';
import { Error } from './error/error';
import { ListTask } from './list-task/list-task';
import { Logout } from './logout/logout';
import { RouteGuard } from './service/route-guard';
import { Task } from './task/task';
import { Createtask } from './createtask/createtask';
import { Registeruser } from './registeruser/registeruser';

export const routes: Routes = [
    { path: '', component: Login },
    { path: 'login', component: Login },
    { path: 'register', component: Registeruser},
    { path: 'welcome/:name', component: Welcome, canActivate:[RouteGuard]},
    { path: 'task', component: ListTask, canActivate:[RouteGuard]},
    {path: 'task/:id', component: Task, canActivate:[RouteGuard]},
    { path: 'logout', component: Logout , canActivate:[RouteGuard]},
    { path: 'createtask/:name', component: Createtask , canActivate:[RouteGuard]},
    { path: '**', component: Error}
];
