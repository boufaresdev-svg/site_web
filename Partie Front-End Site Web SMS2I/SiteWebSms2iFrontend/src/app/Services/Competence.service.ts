import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Competence } from '../Class/Competence';
import { ApiConfigService } from '../core/api-config.service';

@Injectable({ providedIn: 'root' })
export class CompetenceService {
  constructor(private http: HttpClient, private apiConfig: ApiConfigService) {}

  /** POST /api/competences (multipart) */
  addCompetence(formData: FormData): Observable<Competence> {
    return this.http.post<Competence>(this.apiConfig.getCompetencesUrl(), formData);
  }

  /** GET /api/competences/getallcompetence */
  getAllCompetences(): Observable<Competence[]> {
    return this.http.get<Competence[]>(`${this.apiConfig.getCompetencesUrl()}/getallcompetence`);
  }

  /** DELETE /api/competences/{id} */
  deleteCompetence(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiConfig.getCompetencesUrl()}/${id}`);
  }

  /** URL direct du CV (si tu veux un simple <a [href]> …) */
  getCvUrl(id: number): string {
    return `${this.apiConfig.getCompetencesUrl()}/${id}/cv`;
  }

  /** Téléchargement Blob (utile si tu as besoin d’Authorization, etc.) */
  downloadCv(id: number): Observable<Blob> {
    return this.http.get(`${this.apiConfig.getCompetencesUrl()}/${id}/cv`, { responseType: 'blob' });
  }

  getFileUrl(fileName: string) {
  return `${this.apiConfig.getCompetencesUrl()}/files/${encodeURIComponent(fileName)}`;
}

}
