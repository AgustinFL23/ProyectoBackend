import { HttpErrorResponse } from '@angular/common/http';
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) return 'No fue posible conectar con la API. Verifica que el backend esté disponible y que la URL base sea correcta.';
    const body = error.error as { mensaje?: string; message?: string } | null;
    return body?.mensaje || body?.message || `La solicitud no se completó (HTTP ${error.status}).`;
  }
  return error instanceof Error ? error.message : 'Ocurrió un error inesperado.';
}
