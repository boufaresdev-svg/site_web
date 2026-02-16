import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Galeries } from '../Class/Galeries';
import { ApiConfigService } from '../core/api-config.service';

@Injectable({
  providedIn: 'root'
})
export class GalerieService {
  constructor(private http: HttpClient, private apiConfig: ApiConfigService) {}

  getAll(): Observable<Galeries[]> {
    return this.http.get<Galeries[]>(this.apiConfig.getGaleriesUrl());
  }

  getById(id: number): Observable<Galeries> {
    return this.http.get<Galeries>(`${this.apiConfig.getGaleriesUrl()}/${id}`);
  }

  addGalerie(formData: FormData): Observable<Galeries> {
    return this.http.post<Galeries>(`${this.apiConfig.getGaleriesUrl()}/add`, formData);
  }

  updateGalerie(id: number, formData: FormData): Observable<Galeries> {
    return this.http.put<Galeries>(`${this.apiConfig.getGaleriesUrl()}/update/${id}`, formData);
  }

  deleteGalerie(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiConfig.getGaleriesUrl()}/delete/${id}`);
  }
}
