import {
  HttpErrorResponse,
  HttpInterceptorFn,
} from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { ApiErrorResponse, AppHttpError } from '../models/api-error.model';

export const httpErrorInterceptor: HttpInterceptorFn = (request, next) =>
  next(request).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        if (error.status === 0) {
          return throwError(
            () =>
              new AppHttpError(
                'No se pudo conectar con el servidor. Verifica tu conexión.',
                0,
              ),
          );
        }

        const body = error.error as Partial<ApiErrorResponse> | null;

        if (body && typeof body.message === 'string') {
          return throwError(
            () =>
              new AppHttpError(
                body.message as string,
                error.status,
                body.fieldErrors ?? null,
              ),
          );
        }

        return throwError(
          () => new AppHttpError('Ocurrió un error inesperado.', error.status),
        );
      }

      return throwError(() => error);
    }),
  );
