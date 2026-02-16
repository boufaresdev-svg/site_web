import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../core/api-config.service';

export interface InscriptionPFE {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
  classe: string;
  specialite: string;
  sujetTitre: string;
  etat: string;
}

@Injectable({
  providedIn: 'root'
})
export class ViewInscriptionService {
  constructor(private http: HttpClient, private apiConfig: ApiConfigService) {}

  getAll(): Observable<InscriptionPFE[]> {
    return this.http.get<InscriptionPFE[]>(this.apiConfig.getInscriptionsUrl());
  }

  update(id: number, data: Partial<InscriptionPFE>): Observable<InscriptionPFE> {
    return this.http.put<InscriptionPFE>(`${this.apiConfig.getInscriptionsUrl()}/${id}`, data);
  }

  delete(id: number, options?: any): Observable<any> {
    return this.http.delete(`${this.apiConfig.getInscriptionsUrl()}/${id}` , options);
  }

}
