import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { AppHttpError } from '../models/api-error.model';
import { httpErrorInterceptor } from './http-error.interceptor';

describe('httpErrorInterceptor', () => {
  let http: HttpClient;
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([httpErrorInterceptor])),
        provideHttpClientTesting(),
      ],
    });

    http = TestBed.inject(HttpClient);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('maps status 0 to a connection error', () => {
    let caught: unknown;

    http.get('/api/v1/tasks').subscribe({
      error: (error: unknown) => {
        caught = error;
      },
    });

    const request = httpTesting.expectOne('/api/v1/tasks');
    request.error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });

    expect(caught).toBeInstanceOf(AppHttpError);
    expect((caught as AppHttpError).message).toBe(
      'Unable to reach the server. Please check your connection.',
    );
    expect((caught as AppHttpError).status).toBe(0);
    expect((caught as AppHttpError).fieldErrors).toBeNull();
  });

  it('maps backend error messages and field errors', () => {
    let caught: unknown;

    http.post('/api/v1/tasks', {}).subscribe({
      error: (error: unknown) => {
        caught = error;
      },
    });

    const request = httpTesting.expectOne('/api/v1/tasks');
    request.flush(
      {
        timestamp: '2026-01-01T00:00:00Z',
        status: 400,
        error: 'Bad Request',
        message: 'Validation failed',
        path: '/api/v1/tasks',
        fieldErrors: { title: 'Title is required' },
      },
      { status: 400, statusText: 'Bad Request' },
    );

    expect(caught).toBeInstanceOf(AppHttpError);
    expect((caught as AppHttpError).message).toBe('Validation failed');
    expect((caught as AppHttpError).status).toBe(400);
    expect((caught as AppHttpError).fieldErrors).toEqual({ title: 'Title is required' });
  });

  it('falls back to a generic message when no message is present', () => {
    let caught: unknown;

    http.get('/api/v1/tasks').subscribe({
      error: (error: unknown) => {
        caught = error;
      },
    });

    const request = httpTesting.expectOne('/api/v1/tasks');
    request.flush('failure', { status: 500, statusText: 'Server Error' });

    expect(caught).toBeInstanceOf(AppHttpError);
    expect((caught as AppHttpError).message).toBe('An unexpected error occurred.');
    expect((caught as AppHttpError).status).toBe(500);
    expect((caught as AppHttpError).fieldErrors).toBeNull();
  });
});
