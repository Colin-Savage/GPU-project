import { HttpErrorResponse, HttpInterceptorFn, HttpResponse } from '@angular/common/http';
import { catchError, tap, throwError } from 'rxjs';

/** Browser-side network diagnostics; never logs request bodies, query values, headers, or response bodies. */
export const apiDiagnosticsInterceptor: HttpInterceptorFn = (request, next) => {
  const startedAt = performance.now();
  const safeUrl = request.url.split('?')[0];

  return next(request).pipe(
    tap((response) => {
      if (request.url.startsWith('/api/') && response instanceof HttpResponse) {
        console.info('[api-diagnostic] response', {
          method: request.method,
          url: safeUrl,
          status: response.status,
          durationMs: Math.round(performance.now() - startedAt),
        });
      }
    }),
    catchError((error: unknown) => {
      if (request.url.startsWith('/api/')) {
        const status = error instanceof HttpErrorResponse ? error.status : 0;
        console.error('[api-diagnostic] failure', {
          method: request.method,
          url: safeUrl,
          status,
          durationMs: Math.round(performance.now() - startedAt),
          message: status === 0 ? 'Network, CORS, or proxy failure' : 'HTTP error response',
        });
      }
      return throwError(() => error);
    }),
  );
};
