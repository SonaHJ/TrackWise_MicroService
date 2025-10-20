import { ChangeDetectorRef, Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import TaskInfo, { Category, Subcategory, TaskData } from '../service/data/task-data';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Userinfo, Users } from '../service/userdata/userinfo';
import { FileInfo, Storageservice } from '../service/storage/storageservice';

@Component({
  selector: 'app-task',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './task.html',
  styleUrls: ['./task.css']
})
export class Task implements OnInit {
  id: number = 0;
  isEditMode = signal(false);

  // taskInfo as a signal
  taskInfo = signal<TaskInfo>({
    taskId: 1,
    title: '',
    description: '',
    createdUserId: 0,
    userName: '',
    completed: false,
    createdAt: new Date(),
    updatedAt: new Date(),
    categoryId: 0,
    subcategoryId: 0,
    dueDate: new Date(),
    startDate: new Date(),
    assignedToId: 0,
    attachmentUrls: [],
    assignedTo: ''
  });

  categories: Category[] = [];
  subcategories: Subcategory[] = [];
  userList: Users[] = [];

  // Keep a copy for canceling edits
  originalTaskInfo: TaskInfo | null = null;

  loading = signal(false); // loading state
  selectedFiles: File[] = [];
  isGoogleStorage: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private taskData: TaskData,
    private router: Router,
    private userinfo: Userinfo,
    private cdr: ChangeDetectorRef,
    private storageservice: Storageservice,
    private userdata: Userinfo
  ) { }

  ngOnInit() {
    this.id = this.route.snapshot.params['id'];
    this.loading.set(true);

    console.log('Is editmode', this.isEditMode());
    this.userdata.getAllUsers().subscribe({
      next: (users) => {
        console.log('Fetched users:', users);
        this.userList = users;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Error fetching users:', error);
      }
    });
    // Load categories and THEN load the task
    this.taskData.getCategoriesWithSubcategories().subscribe({
      next: (data) => {
        this.categories = data;

        // Only now load task if ID is valid
        if (this.id !== -1) {
          this.taskData.getTaskInfo(this.id).subscribe({
            next: (data: TaskInfo) => {
              this.taskInfo.set(data);

              // Ensure subcategories are loaded based on category
              if (data.categoryId) {
                this.onCategoryChange(data.categoryId);
              }

              if (data.createdUserId) {
                this.getUserInfoOnId(data.createdUserId, false);
              }
              if (data.assignedToId) {
                this.getUserInfoOnId(data.assignedToId, true);
              }
              this.loading.set(false);
            },
            error: (err) => {
              console.error('Error fetching task info:', err);
              this.loading.set(false);
            }
          });
        } else {
          this.loading.set(false);
        }
      },
      error: (err) => {
        console.error('Error loading categories:', err);
        this.loading.set(false);
      }
    });
  }

  getUserInfoOnId(createdUserId: number, assignedToValue: boolean) {
    console.log('Task ID:', this.id);
    console.log('User ID:', this.taskInfo().createdUserId);
    this.userinfo.getUserBasedOnId(createdUserId).subscribe({
      next: (user) => {
        console.log('Fetched users:', user);
        this.loading.set(false);
        if (assignedToValue) {
          console.log('Assigned to:', this.taskInfo().assignedTo);
          this.taskInfo.update(t => ({ ...t, assignedTo: user.username }));
          console.log('Assigned to:', this.taskInfo().assignedTo);
          return;
        }
        this.taskInfo.update(t => ({ ...t, userName: user.username }));
        console.log('User name:', this.taskInfo().userName);
      },
      error: (error) => {
        console.error('Error fetching users:', error);
        this.loading.set(false);
      }
    });
  }

  onCategoryChange(categoryId: number | null) {
    if (categoryId == null) {
      this.subcategories = [];
      this.taskInfo.update(t => ({ ...t, subcategoryId: null }));
      return;
    }

    const selected = this.categories.find(c => c.categoryId === +categoryId);
    this.subcategories = selected?.subcategories ?? [];

    // Only clear subcategory if not valid for this category
    const currentSubcatId = this.taskInfo().subcategoryId;
    const valid = this.subcategories.some(sub => sub.subcategoryId === currentSubcatId);

    if (!valid) {
      this.taskInfo.update(t => ({ ...t, subcategoryId: null }));
    }
  }


  saveTask(): void {
    console.log('Saving task:', this.taskInfo());
    if(this.selectedFiles.length > 0){
      alert('Please upload selected files before saving the task.');
      return;
    }
    this.taskData.updateTask(this.taskInfo()).subscribe({
      next: () => {
        this.isEditMode.set(false);
        console.log('Task updated successfully');
      },
      error: (err) => {
        console.error('Failed to update task:', err);
      }
    });
  }

  goBack() {
    console.log('Navigating back');
    this.router.navigate(['/task']);
  }

  enableEdit() {
    this.isEditMode.set(true);
    this.originalTaskInfo = JSON.parse(JSON.stringify(this.taskInfo()));
  }

  cancelEdit() {
    this.isEditMode.set(false);
    if (this.originalTaskInfo) {
      this.taskInfo.set(this.originalTaskInfo);
    }
  }

  removeFile(index: number): void {
    this.selectedFiles.splice(index, 1);
  }
  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      const newFiles = Array.from(input.files);

      newFiles.forEach(file => {
        if (!this.selectedFiles.some(f => f.name === file.name)) {
          this.selectedFiles.push(file);
        }
      });
    }

    // Clear input value to allow re-selecting same file again if needed
    input.value = '';
  }

  get selectedFileNames(): string {
    return this.selectedFiles.map(file => file.name).join(', ');
  }

  uploadFiles(): void {
  if (this.selectedFiles.length === 0) {
    alert('Please select files to upload.');
    return;
  }

  const formData = new FormData();
  this.selectedFiles.forEach(file => formData.append('files', file));
  formData.append('isGoogleStorage', this.isGoogleStorage.toString());

  this.storageservice.uploadFiles(formData).subscribe({
    next: (response: FileInfo[]) => {
      console.log('Files uploaded successfully:', response);

      const existingFiles = this.taskInfo().attachmentUrls ?? [];

      // Avoid duplicates based on fileUrl
      const newFiles = response.filter(
        newFile => !existingFiles.some(existing => existing.fileUrl === newFile.fileUrl)
      );

      const updatedUrls: FileInfo[] = [...existingFiles, ...newFiles];

      this.taskInfo.update(task => ({
        ...task,
        attachmentUrls: updatedUrls
      }));

      console.log('Updated uploaded URLs:', this.taskInfo().attachmentUrls);

      this.selectedFiles = [];
      this.cdr.detectChanges();
    },
    error: (err) => {
      console.error('File upload failed:', err);
    }
  });
}

  removeUploadedFile(url: string): void {
  console.log('Removing uploaded file:', url);

  const filename = this.getFileNameFromUrl(url);
  if (!filename) return;

  const isGCS = this.isGoogleStorageUrl(url);

  this.storageservice.deleteFile(filename, isGCS).subscribe({
    next: () => {
      this.taskInfo.update(task => ({
        ...task,
        attachmentUrls: (task.attachmentUrls ?? []).filter(file => file.fileUrl !== url)
      }));

      console.log('Updated attachmentUrls:', this.taskInfo().attachmentUrls);
    },

    error: (err) => {
      console.error('Error deleting file:', err);
    }
  });

  // This is optional — might not be necessary if signals are triggering change detection
  this.cdr.detectChanges();
}

  getFileNameFromUrl(url: string): string {
    try {
      if (this.isGoogleStorageUrl(url)) {
        return url.substring(url.lastIndexOf('/') + 1);
      } else {
        const path = url.split('?')[0];
        return path.substring(path.lastIndexOf('/') + 1);
      }
    } catch {
      return url;
    }
  }

  isGoogleStorageUrl(url: string): boolean {
    return url.includes('storage.googleapis.com');
  }
}
