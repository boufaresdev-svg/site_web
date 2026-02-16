import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, Observable, tap, throwError } from 'rxjs';
import { SujetsParTypeDTO } from '../Class/SujetsParTypeDTO';
import { ApiConfigService } from '../core/api-config.service';




@Injectable({
  providedIn: 'root'
})
export class SujetPfeService {
  constructor(private http: HttpClient, private apiConfig: ApiConfigService) {}

  getSujetsConfirmesGroupes(): Observable<SujetsParTypeDTO> {
    return this.http.get<SujetsParTypeDTO>(`${this.apiConfig.getSujetsUrl()}/confirmes-groupes`).pipe(
      tap(data => console.log('✅ Données reçues depuis l\'API :', data)),
      catchError(error => {
        console.error('❌ Erreur lors de l\'appel à l\'API :', error);
        return throwError(() => error);
      })
    );
  }
}
