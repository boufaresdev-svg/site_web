import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { ApiConfigService } from '../core/api-config.service';

export interface Notification {
  id: number;
  message: string;
  type: string;
  createdAt: string;
  seen: boolean;
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private weatherApiKey = 'd4018802d6ad0ae758708a18a30c201b';
  private city = 'Msaken';

  constructor(private http: HttpClient, private apiConfig: ApiConfigService) {}

  // 🔔 Notifications
  getAllNotifications(): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${this.apiConfig.getNotificationsUrl()}/all`);
  }

  getUnseenNotifications(): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${this.apiConfig.getNotificationsUrl()}/unseen`);
  }

  markAsSeen(id: number): Observable<void> {
    return this.http.put<void>(`${this.apiConfig.getNotificationsUrl()}/markAsSeen/${id}`, {});
  }

  deleteNotification(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiConfig.getNotificationsUrl()}/delete/${id}`, {});
  }

  // 🌤 Météo
  getCurrentWeather(): Observable<{ temp: number; desc: string; icon: string }> {
    const url = `https://api.openweathermap.org/data/2.5/weather?q=${this.city}&appid=${this.weatherApiKey}&units=metric&lang=fr`;

    return this.http.get<any>(url).pipe(
      map(response => ({
        temp: response.main.temp,
        desc: response.weather[0].description,
        icon: response.weather[0].icon
      }))
    );
  }
}
