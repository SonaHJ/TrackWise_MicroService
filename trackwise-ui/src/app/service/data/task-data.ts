import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { FileInfo } from '../storage/storageservice';

@Injectable({
  providedIn: 'root'
})
export class TaskData {
  constructor(private http: HttpClient) {}

  getAllTasks(name: String) {
    return this.http.get<TaskInfo[]>(`${environment.apiUrl}/tasks/all`);
  }

  getTasks(page: number, size: number) {
    return this.http.get<PageResponse<TaskInfo>>(
      `${environment.apiUrl}/tasks/all?page=${page}&size=${size}`
    );
  }

  deleteTask(taskId: number, createdUserId: number) {
    return this.http.delete(`${environment.apiUrl}/tasks/${taskId}/${createdUserId}`);
  }

  getTaskInfo(taskId: number) {
    return this.http.get<TaskInfo>(`${environment.apiUrl}/tasks/${taskId}`);
  }

  updateTask(task: TaskInfo) {
    return this.http.put(`${environment.apiUrl}/tasks/${task.taskId}/${task.createdUserId}`, task);
  }

  createTask(task: TaskInfo) {
    return this.http.post<TaskInfo>(`${environment.apiUrl}/tasks`, task);
  }

  getCategoriesWithSubcategories() {
    console.log('Get --- getCategoriesWithSubcategories');
    return this.http.get<Category[]>(`${environment.apiUrl}/categories/with-subcategories`);
  }

  getTasksByCategory(categoryId: number) {
    return this.http.get<TaskInfo[]>(`${environment.apiUrl}/tasks/category/${categoryId}`);
  }

  getTasksByCategoryAndSubcategories(categoryId: number, subcategoryIds: number[]) {
    let params = new HttpParams();
    subcategoryIds.forEach(id => {
      params = params.append('subcategoryIds', id.toString());
    });

    return this.http.get<TaskInfo[]>(`${environment.apiUrl}/tasks/category/${categoryId}/subcategories`, { params });
  }

  getTasksByFilters(
    page: number,
    size: number,
    categoryId?: number,
    subcategoryIds?: number[],
    statuses?: string[],
    title?: string,
  ) {
    let params = new HttpParams();

    if (categoryId) {
      params = params.set('categoryId', categoryId.toString());
    }

    if (subcategoryIds && subcategoryIds.length > 0) {
      subcategoryIds.forEach(id => {
        params = params.append('subcategoryIds', id.toString());
      });
    }

    if (statuses && statuses.length > 0) {
      statuses.forEach(status => {
        params = params.append('statuses', status);
      });
    }
    if (title && title.trim()) {
      params = params.set('title', title.trim());
    }

    return this.http.get<PageResponse<TaskInfo>>(
      `${environment.apiUrl}/tasks/filter?page=${page}&size=${size}`, 
      { params }
    );
  }
}

export interface PageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  number: number;
  size: number;
}

export default interface TaskInfo {
  taskId: number;
  title: string;
  description: string;
  createdUserId: number;
  userName?: string;

  categoryId: number | null;
  categoryName?: string;

  subcategoryId: number | null;
  subcategoryName?: string;

  priority?: 'LOW' | 'MEDIUM' | 'HIGH';
  status?: 'TODO' | 'IN_PROGRESS' | 'DONE';

  dueDate: Date | null;
  startDate: Date | null;

  estimatedHours?: number;
  actualHours?: number;

  assignedTo?: string;
  assignedToId?: number;
  tags?: string;
  attachmentUrls?: FileInfo[];

  completed: boolean;
  completedAt?: string;

  createdAt: Date | null;
  updatedAt: Date | null;
}

export interface Subcategory {
  subcategoryId: number;
  name: string;
  categoryId: number;
}

export interface Category {
  categoryId: number;
  name: string;
  subcategories: Subcategory[];
}
