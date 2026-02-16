import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Contact } from '../Class/Contact';
import { ApiConfigService } from '../core/api-config.service';


@Injectable({ providedIn: 'root' })
export class ContactService {
  constructor(private http: HttpClient, private apiConfig: ApiConfigService) {}

sendMessage(contact: Contact): Observable<string> {
  return this.http.post(`${this.apiConfig.getContactUrl()}/send`, contact, { responseType: 'text' });
}

  getAllContacts(): Observable<Contact[]> {
    return this.http.get<Contact[]>(`${this.apiConfig.getContactUrl()}/allcontact`);
  }

  getContactById(id: number): Observable<Contact> {
    return this.http.get<Contact>(`${this.apiConfig.getContactUrl()}/getcontact/${id}`);
  }

  updateContact(id: number, contact: Contact): Observable<string> {
    return this.http.put(`${this.apiConfig.getContactUrl()}/modifcontact/${id}`, contact, { responseType: 'text' });
  }

  deleteContact(id: number): Observable<string> {
    return this.http.delete(`${this.apiConfig.getContactUrl()}/deletecontact/${id}`, { responseType: 'text' });
  }

}
