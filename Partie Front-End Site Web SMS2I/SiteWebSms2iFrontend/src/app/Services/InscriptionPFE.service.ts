import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { InscriptionPFE } from '../Class/InscriptionPFE';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../core/api-config.service';




@Injectable({
  providedIn: 'root'
})
export class InscriptionPFEService {
  constructor(private http: HttpClient, private apiConfig: ApiConfigService) {}

  createInscription(sujetId: number, inscription: InscriptionPFE): Observable<any> {
    return this.http.post(`${this.apiConfig.getInscriptionsUrl()}/sujet/${sujetId}`, inscription);
  }
}
