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
                'Unable to reach the server. Please check your connection.',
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
          () => new AppHttpError('An unexpected error occurred.', error.status),
        );
      }

      return throwError(() => error);
    }),
  );
