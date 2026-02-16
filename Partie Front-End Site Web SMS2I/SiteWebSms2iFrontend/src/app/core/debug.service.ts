import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class DebugService {

  logEnvironmentInfo() {
    console.group('🔍 Environment Debug Information');
    console.log('Environment Name:', (environment as any).envName || 'unknown');
    console.log('Production Mode:', environment.production);
    console.log('API URL:', environment.apiUrl);
    console.log('Current Location:', window.location.href);
    console.log('User Agent:', navigator.userAgent);
    console.groupEnd();
  }

  checkApiEndpoint() {
    const apiUrl = environment.apiUrl;
    console.group('🌐 API Endpoint Check');
    console.log('Configured API URL:', apiUrl);

    // Test DNS resolution
    fetch(`${apiUrl}/health`, { method: 'HEAD' })
      .then(response => {
        console.log('✅ API endpoint is reachable:', response.status);
      })
      .catch(error => {
        console.warn('⚠️ API endpoint check failed:', error.message);
        console.log('This might indicate a CORS, DNS, or server configuration issue');
      });

    console.groupEnd();
  }

  monitorApiCalls() {
    // Override fetch to monitor API calls
    const originalFetch = window.fetch;
    window.fetch = function(...args) {
      const [url, options] = args;
      if (typeof url === 'string' && url.includes('/api/')) {
        console.log('🚀 API Call:', url, options?.method || 'GET');
      }
      return originalFetch.apply(this, args);
    };
  }
}
