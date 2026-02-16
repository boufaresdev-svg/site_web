import { Injectable, InjectionToken, inject } from '@angular/core';
import { environment } from '../../environments/environment';

// Injection token for API configuration
export const API_CONFIG = new InjectionToken<ApiConfig>('api.config');

export interface ApiConfig {
  apiUrl: string;
}

@Injectable({
  providedIn: 'root'
})
export class ApiConfigService {
  private readonly baseApiUrl = environment.apiUrl;

  constructor() {
    // Debug logging to verify correct environment is loaded
    console.log('ApiConfigService initialized with:', {
      apiUrl: this.baseApiUrl,
      environment: environment.envName || 'unknown',
      production: environment.production
    });
  }

  // Helper method to build full URLs for specific endpoints
  getAuthUrl(): string {
    return `${this.baseApiUrl}/auth`;
  }

  getUsersUrl(): string {
    return `${this.baseApiUrl}/users`;
  }

  getFormationsUrl(): string {
    return `${this.baseApiUrl}/formations`;
  }

  getInscriptionsFormationUrl(): string {
    return `${this.baseApiUrl}/inscriptions/formation`;
  }

  getContactUrl(): string {
    return `${this.baseApiUrl}/contact`;
  }

  getCompetencesUrl(): string {
    return `${this.baseApiUrl}/competences`;
  }

  getGaleriesUrl(): string {
    return `${this.baseApiUrl}/galeries`;
  }

  getMaquettesUrl(): string {
    return `${this.baseApiUrl}/maquettes`;
  }

  getDemandesUrl(): string {
    return `${this.baseApiUrl}/demandes`;
  }

  getAvisUrl(): string {
    return `${this.baseApiUrl}/avis`;
  }

  getNotificationsUrl(): string {
    return `${this.baseApiUrl}/notifications`;
  }

  getProjetsUrl(): string {
    return `${this.baseApiUrl}/projets`;
  }

  getSujetsUrl(): string {
    return `${this.baseApiUrl}/sujets`;
  }

  getInscriptionsUrl(): string {
    return `${this.baseApiUrl}/inscriptions`;
  }

  // Base API URL getter
  getApiUrl(): string {
    return this.baseApiUrl;
  }
}
