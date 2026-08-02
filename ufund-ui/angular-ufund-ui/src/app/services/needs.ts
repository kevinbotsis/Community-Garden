/**
 * @author Sahil Bachu, Levi Haley
 */
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Need } from '../models/need.model';
import { AuthService } from './auth';

@Injectable({
  providedIn: 'root'
})
export class NeedsService {

  private apiUrl = 'http://localhost:8080/needs';

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) { }

  private get readHeaders() {
    return {
      headers: {
        sessionKey: this.authService.getSessionKey() || '',
        'Session-Key': this.authService.getSessionKey() || ''
      }
    };
  }

  private get writeHeaders() {
    return {
      headers: {
        sessionKey: this.authService.getSessionKey() || '',
        'Session-Key': this.authService.getSessionKey() || ''
      }
    };
  }

  getAllNeeds(): Observable<Need[]> {
    return this.http.get<Need[]>(this.apiUrl, this.readHeaders);
  }

  searchNeeds(name: string): Observable<Need[]> {
    return this.http.get<Need[]>(`${this.apiUrl}?name=${name}`, this.readHeaders);
  }

  getNeed(id: string): Observable<Need> {
    return this.http.get<Need>(`${this.apiUrl}/${id}`, this.readHeaders);
  }

  createNeed(need: Need): Observable<Need> {
    return this.http.post<Need>(this.apiUrl, need, this.writeHeaders);
  }

  updateNeed(need: Need): Observable<Need> {
    return this.http.put<Need>(this.apiUrl, need, this.writeHeaders);
  }

  deleteNeed(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`, this.writeHeaders);
  }

  getDeletedNeeds(): Observable<Need[]> {
    return this.http.get<Need[]>(`${this.apiUrl}/deleted`, this.readHeaders);
  }

  restoreNeed(id: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/${id}/restore`, {}, this.writeHeaders);
  }

  hardDeleteNeed(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}/hard`, this.writeHeaders);
  }

  generateDescription(name: string, category: string): Observable<string> {
    return this.http.get(`${this.apiUrl}/generate-description?name=${name}&category=${category}`, {responseType: 'text'});
  }

  generateCost(name: string): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/generate-cost?name=${name}`);
  }
}