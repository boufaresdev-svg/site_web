import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { User } from '../Class/User';
import { ApiConfigService } from '../core/api-config.service';


@Injectable({
  providedIn: 'root'
})

export class UserService {
  constructor(private http: HttpClient, private apiConfig: ApiConfigService) { }

  private getHeaders() {
    return new HttpHeaders({
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${localStorage.getItem('token')}`
    });
  }

  getAllUsers(): Observable<User[]> {
    return this.http.get<User[]>(this.apiConfig.getUsersUrl() + '/getalluser', { headers: this.getHeaders() });
  }

  getUserById(id: number): Observable<User> {
    return this.http.get<User>(`${this.apiConfig.getUsersUrl()}/${id}`, { headers: this.getHeaders() });
  }

  updateUser(id: number, user: User): Observable<User> {
    return this.http.put<User>(`${this.apiConfig.getUsersUrl()}/${id}`, user, { headers: this.getHeaders() });
  }

  deleteUser(id: number): Observable<any> {
    return this.http.delete(`${this.apiConfig.getUsersUrl()}/${id}`, { headers: this.getHeaders() });
  }
}
