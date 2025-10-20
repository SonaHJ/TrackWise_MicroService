import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class Storageservice {
  constructor(private http: HttpClient) {
  }

  uploadFiles(formData: FormData) {
    return this.http.post<FileInfo[]>('http://localhost:5555/upload', formData);
  }

  deleteFile(filename: string, isGoogle: boolean) {
    return this.http.delete(`http://localhost:5555/files/${filename}?isGoogleStorage=${isGoogle}`);
  }

}
export interface FileInfo {
  fileName: string;
  fileUrl: string;
  signedFileUrl: string;
}