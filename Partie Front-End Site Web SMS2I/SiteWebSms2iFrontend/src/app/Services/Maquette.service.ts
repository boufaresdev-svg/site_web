import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PropositionMaquette } from '../Class/PropositionMaquette';
import { Observable } from 'rxjs';
import { DemandeMaquette } from '../Class/DemandeMaquette';
import { ApiConfigService } from '../core/api-config.service';

@Injectable({
  providedIn: 'root'
})
export class MaquetteService {
  constructor(private http: HttpClient, private apiConfig: ApiConfigService) {}

  getAll(): Observable<PropositionMaquette[]> {
    return this.http.get<PropositionMaquette[]>(`${this.apiConfig.getMaquettesUrl()}/all`);
  }

  getById(id: number): Observable<PropositionMaquette> {
    return this.http.get<PropositionMaquette>(`${this.apiConfig.getMaquettesUrl()}/${id}`);
  }

  downloadFile(fichierNom: string): Observable<Blob> {
    return this.http.get(`${this.apiConfig.getMaquettesUrl()}/files/${fichierNom}`, {
      responseType: 'blob'
    });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiConfig.getMaquettesUrl()}/${id}`);
  }

  getAlls(): Observable<DemandeMaquette[]> {
    return this.http.get<DemandeMaquette[]>(`${this.apiConfig.getDemandesUrl()}/getalldemande`);
  }

  getByIds(id: number): Observable<DemandeMaquette> {
    return this.http.get<DemandeMaquette>(`${this.apiConfig.getDemandesUrl()}/${id}`);
  }

  deletes(id: number): Observable<any> {
    return this.http.delete(`${this.apiConfig.getDemandesUrl()}/${id}`);
  }
}


