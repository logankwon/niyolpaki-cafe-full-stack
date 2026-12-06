import { HttpClient } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, finalize, map, of, shareReplay, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import type { components } from '../api/schema';
import { SessionProfile } from '../models/api.models';

type SessionEnvelope = components['schemas']['ApiEnvelopeSessionProfile'];

@Injectable({ providedIn: 'root' })
export class SessionService {
  readonly current = signal<SessionProfile | null>(null);
  private inflight: Observable<SessionProfile | null> | null = null;

  constructor(
    private http: HttpClient,
    private router: Router,
  ) {
    localStorage.removeItem('authData');
  }

  remember(profile: SessionProfile): void {
    this.current.set(profile);
  }

  ensure(): Observable<SessionProfile | null> {
    const stored = this.current();
    if (stored) {
      return of(stored);
    }
    if (!this.inflight) {
      this.inflight = this.http
        .get<SessionEnvelope>(`${environment.baseUrl}/auth/me`, { withCredentials: true })
        .pipe(
          map((response) => response.data ?? null),
          tap((profile) => {
            if (profile) {
              this.remember(profile);
            }
          }),
          catchError(() => of(null)),
          finalize(() => {
            this.inflight = null;
          }),
          shareReplay({ bufferSize: 1, refCount: false }),
        );
    }
    return this.inflight;
  }

  signOut(): void {
    this.current.set(null);
    this.http.post(`${environment.baseUrl}/auth/logout`, {}, { withCredentials: true }).subscribe({
      complete: () => void this.router.navigate(['/authentication/login']),
      error: () => void this.router.navigate(['/authentication/login']),
    });
  }
}
