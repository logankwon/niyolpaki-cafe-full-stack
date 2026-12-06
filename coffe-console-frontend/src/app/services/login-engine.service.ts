import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, catchError, map, of, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import type { components } from '../api/schema';
import { SessionProfile } from '../models/api.models';
import { SessionService } from './session.service';

type SessionEnvelope = components['schemas']['ApiEnvelopeSessionProfile'];

@Injectable({ providedIn: 'root' })
export class LoginEngineService {
  constructor(
    private http: HttpClient,
    private session: SessionService,
  ) {}

  login(username: string, password: string): Observable<SessionProfile> {
    return this.http
      .post<SessionEnvelope>(`${environment.baseUrl}/auth/login`, { username, password })
      .pipe(
        map((response) => {
          if (!response.data) {
            throw new Error('sesión vacía');
          }
          return response.data;
        }),
        tap((profile) => this.session.remember(profile)),
      );
  }

  refresh(): Observable<boolean> {
    return this.http.post<SessionEnvelope>(`${environment.baseUrl}/auth/refresh`, {}).pipe(
      tap((response) => {
        if (response.data) {
          this.session.remember(response.data);
        }
      }),
      map(() => true),
      catchError(() => of(false)),
    );
  }
}
