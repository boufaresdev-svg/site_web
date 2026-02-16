import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Projet } from '../Class/Projet';
import { ApiConfigService } from '../core/api-config.service';

@Injectable({
  providedIn: 'root'
})
export class ProjetService {
  constructor(private http: HttpClient, private apiConfig: ApiConfigService) {}

  /**
   * Récupérer tous les projets (aucun header nécessaire)
   */
  getAllProjets(): Observable<Projet[]> {
    return this.http.get<Projet[]>(`${this.apiConfig.getProjetsUrl()}/getallprojets`);
  }

  /**
   * Ajouter un projet avec une image (multipart/form-data)
   */
  createProjetWithImage(formData: FormData): Observable<Projet> {
    return this.http.post<Projet>(`${this.apiConfig.getProjetsUrl()}/upload`, formData);
  }

  /**
   * Modifier un projet avec une nouvelle image ou non
   */
  updateProjetWithImage(id: number, formData: FormData): Observable<Projet> {
    return this.http.put<Projet>(`${this.apiConfig.getProjetsUrl()}/upload/${id}`, formData);
  }

  /**
   * Supprimer un projet par ID
   */
  deleteProjet(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiConfig.getProjetsUrl()}/${id}`);
  }
}
