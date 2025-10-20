import { ChangeDetectorRef, Component } from '@angular/core';
import TaskInfo, { Category, Subcategory, TaskData } from '../service/data/task-data';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Loginservice, UserProfile } from '../service/loginservice';
import { Userinfo, Users } from '../service/userdata/userinfo';
import { FileInfo, Storageservice } from '../service/storage/storageservice';

@Component({
  selector: 'app-createtask',
  imports: [FormsModule, CommonModule],
  templateUrl: './createtask.html',
  styleUrl: './createtask.css'
})
export class Createtask {
  taskInfo: TaskInfo = {
    taskId: 0,
    title: '',
    description: '',
    createdUserId: null as any,
    userName: '',
    completed: false,
    createdAt: null as any,
    updatedAt: null as any,
    categoryId: null,
    assignedToId: 0,
    assignedTo: '',
    subcategoryId: null,
    attachmentUrls: [],
    dueDate: null as any,
    startDate: null as any
  };

  categories: Category[] = [];
  subcategories: Subcategory[] = [];
  currentUser: UserProfile | null = null;
  userList: Users[] = [];
  selectedFiles: File[] = [];
  uploadedUrls: string[] = [];
  isGoogleStorage: boolean = false;

  constructor(
    private taskData: TaskData,
    private router: Router,
    private loginService: Loginservice,
    private cdr: ChangeDetectorRef,
    private userdata: Userinfo,
    private storageservice: Storageservice
  ) { }

  ngOnInit(): void {
    this.userdata.getAllUsers().subscribe({
      next: (users) => {
        this.userList = users;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Error fetching users:', error);
      }
    });

    this.loginService.getCurrentUserProfile().subscribe({
      next: (profile) => {
        this.currentUser = profile;
        this.taskInfo.createdUserId = profile.id;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Could not fetch user profile', err);
      }
    });

    this.taskData.getCategoriesWithSubcategories().subscribe({
      next: (data) => {
        this.categories = data;
        this.cdr.detectChanges();

        // Preselect subcategories if editing
        if (this.taskInfo.categoryId !== null) {
          this.onCategoryChange(this.taskInfo.categoryId);
        }
      },
      error: (err) => {
        console.error('Error loading categories:', err);
      }
    });
  }

  saveTask(): void {
    console.log('Saving task:', this.taskInfo.attachmentUrls);

    if(this.selectedFiles.length > 0){
      alert('Please upload selected files before saving the task.');
      return;
    }

    this.taskData.createTask(this.taskInfo).subscribe({
      next: (response) => {
        console.log('Task created:', response);
        this.router.navigate(['task', response.taskId]);
      },
      error: (err) => {
        console.error('Failed to create task:', err);
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/task']);
    if (this.taskInfo.attachmentUrls && this.taskInfo.attachmentUrls.length > 0) {
      this.taskInfo.attachmentUrls.forEach(fileInfo => {
        const filename = this.getFileNameFromUrl(fileInfo.fileName);
        if (filename) {
          this.storageservice.deleteFile(filename, this.isGoogleStorageUrl(fileInfo.fileUrl)).subscribe({});
        }
      });
    }
  }

  onCategoryChange(categoryId: number | null): void {
    if (categoryId == null) {
      this.subcategories = [];
      this.taskInfo.subcategoryId = null;
      return;
    }

    const selectedCategory = this.categories.find(cat => cat.categoryId === categoryId);
    this.subcategories = selectedCategory?.subcategories ?? [];
    this.taskInfo.subcategoryId = null;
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

  removeFile(index: number): void {
    this.selectedFiles.splice(index, 1);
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

      const existingUrls = this.taskInfo.attachmentUrls ?? [];

      // Filter out duplicates based on fileUrl
      const newFiles: FileInfo[] = response.filter(
        newFile => !existingUrls.some(existing => existing.fileUrl === newFile.fileUrl)
      );

      this.taskInfo.attachmentUrls = [...existingUrls, ...newFiles];

      console.log('Updated uploaded attachments:', this.taskInfo.attachmentUrls);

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
      this.taskInfo.attachmentUrls = (this.taskInfo.attachmentUrls ?? []).filter(file => file.fileUrl !== url);
      console.log('Updated attachmentUrls:', this.taskInfo.attachmentUrls);
      this.cdr.detectChanges();
    },
    error: (err) => {
      console.error('Error deleting file:', err);
    }
  });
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
