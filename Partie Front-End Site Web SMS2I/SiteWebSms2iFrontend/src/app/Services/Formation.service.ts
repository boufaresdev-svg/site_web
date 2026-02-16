import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Formation } from '../formation/formation';
import { Observable } from 'rxjs';
import { FormationsParTypeDTO } from '../Class/FormationsParTypeDTO';
import { Formations } from '../Class/Formations';
import { InscriptionFormation } from '../Class/InscriptionFormation';
import { ApiConfigService } from '../core/api-config.service';

@Injectable({
  providedIn: 'root'
})
export class FormationService {
  constructor(private http: HttpClient, private apiConfig: ApiConfigService) {}

  submitFormation(formation: Formation): Observable<Formation> {
    return this.http.post<Formation>(this.apiConfig.getFormationsUrl(), formation);
  }

  getFormationsParType(): Observable<FormationsParTypeDTO> {
    return this.http.get<FormationsParTypeDTO>(`${this.apiConfig.getFormationsUrl()}/confirmetype`);
  }

  getAllFormations(): Observable<Formations[]> {
    return this.http.get<Formations[]>(`${this.apiConfig.getFormationsUrl()}/getallformation`);
  }

  updateFormation(id: number, formation: Formations): Observable<Formations> {
    return this.http.put<Formations>(`${this.apiConfig.getFormationsUrl()}/${id}`, formation);
  }

  deleteFormation(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiConfig.getFormationsUrl()}/${id}`);
  }

    getAll(): Observable<InscriptionFormation[]> {
    return this.http.get<InscriptionFormation[]>(this.apiConfig.getInscriptionsFormationUrl());
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiConfig.getInscriptionsFormationUrl()}/${id}`);
  }

update(id: number, data: InscriptionFormation): Observable<any> {
  return this.http.put(`${this.apiConfig.getInscriptionsFormationUrl()}/${id}`, data);
}




}
