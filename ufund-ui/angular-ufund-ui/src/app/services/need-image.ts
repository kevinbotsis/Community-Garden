/**
 * @author Sahil Bachu
 */
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth';

@Injectable({
  providedIn: 'root'
})
export class NeedImageService {

  private baseUrl = 'http://localhost:8080/need-images';

  constructor(private http: HttpClient, private authService: AuthService) {}

  private get writeHeaders() {
    return {
      headers: { 'Session-Key': this.authService.getSessionKey() || '' }
    };
  }

  /**
   * Returns the raw image URL for use directly in <img [src]> for da html
   * 
   */
  getImageUrl(needId: string): string {
    return `${this.baseUrl}/${needId}`;
  }

  /**
   * image gen from admin
   * Returns 201 on success 409 if exists 404 is not foud
   */
  generateImage(needId: string): Observable<unknown> {
    return this.http.post(`${this.baseUrl}/${needId}/generate`, {}, this.writeHeaders);
  }
}
