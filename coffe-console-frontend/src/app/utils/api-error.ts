import { HttpErrorResponse } from '@angular/common/http';

export function apiErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as { detail?: string; message?: string } | null;
    if (body && typeof body.detail === 'string' && body.detail.length > 0) {
      return body.detail;
    }
    if (body && typeof body.message === 'string' && body.message.length > 0) {
      return body.message;
    }
    if (error.status === 0) {
      return 'No hay conexión con la API. Revisa que el backend esté en el puerto 5050.';
    }
  }
  return 'No se pudo completar la operación.';
}
