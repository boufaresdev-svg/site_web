import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../core/api-config.service';

@Injectable({
  providedIn: 'root'
})
export class InscriptionService {
  constructor(private http: HttpClient, private apiConfig: ApiConfigService) {}

  getTypes(): Observable<string[]> {
    return this.http.get<string[]>(`${this.apiConfig.getInscriptionsFormationUrl()}/types`);
  }

  getFormationsByType(type: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiConfig.getInscriptionsFormationUrl()}/typeformations?type=${type}`);
  }

  register(data: any): Observable<any> {
    return this.http.post(`${this.apiConfig.getInscriptionsFormationUrl()}`, data);
  }
}
