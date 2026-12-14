import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Observable, firstValueFrom } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { environment } from '../../../../environments/environment';
import { httpErrorInterceptor } from '../../../core/interceptors/http-error.interceptor';
import { Task } from '../../../core/models/task.model';
import { TaskStoreService } from './task-store.service';

const syncValue = <T>(source: Observable<T>): T => {
  let value!: T;
  const subscription = source.subscribe((next) => {
    value = next;
  });
  subscription.unsubscribe();
  return value;
};

describe('TaskStoreService', () => {
  const baseUrl = `${environment.apiBaseUrl}/tasks`;
  let service: TaskStoreService;
  let httpTesting: HttpTestingController;

  const firstTask: Task = {
    id: 'task-1',
    title: 'First',
    description: 'First description',
    completed: false,
    createdDate: '2026-01-01',
    createdTime: '10:00:00',
    createdAt: '2026-01-01T10:00:00Z',
  };

  const secondTask: Task = {
    id: 'task-2',
    title: 'Second',
    description: 'Second description',
    completed: true,
    createdDate: '2026-01-02',
    createdTime: '11:00:00',
    createdAt: '2026-01-02T11:00:00Z',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([httpErrorInterceptor])),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(TaskStoreService);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('starts with empty tasks, no loading, no submitting and no error', async () => {
    expect(await firstValueFrom(service.tasks$)).toEqual([]);
    expect(await firstValueFrom(service.loading$)).toBe(false);
    expect(await firstValueFrom(service.submitting$)).toBe(false);
    expect(await firstValueFrom(service.error$)).toBeNull();
  });

  it('loads tasks and toggles loading state', () => {
    service.loadTasks();
    expect(syncValue(service.loading$)).toBe(true);

    const request = httpTesting.expectOne(baseUrl);
    request.flush([firstTask, secondTask]);

    expect(syncValue(service.loading$)).toBe(false);
    expect(syncValue(service.tasks$)).toEqual([firstTask, secondTask]);
  });

  it('derives total, completed and pending counts', () => {
    service.loadTasks();
    httpTesting.expectOne(baseUrl).flush([firstTask, secondTask]);

    expect(syncValue(service.totalCount$)).toBe(2);
    expect(syncValue(service.completedCount$)).toBe(1);
    expect(syncValue(service.pendingCount$)).toBe(1);
  });

  it('captures load errors and clears them on retry', () => {
    service.loadTasks();
    httpTesting
      .expectOne(baseUrl)
      .flush(
        { timestamp: '', status: 500, error: 'Error', message: 'Load failed', path: baseUrl },
        { status: 500, statusText: 'Server Error' },
      );

    expect(syncValue(service.error$)).toBe('Load failed');
    expect(syncValue(service.loading$)).toBe(false);

    service.loadTasks();
    expect(syncValue(service.error$)).toBeNull();
    httpTesting.expectOne(baseUrl).flush([]);
  });

  it('creates a task and prepends it', () => {
    service.loadTasks();
    httpTesting.expectOne(baseUrl).flush([firstTask]);

    let created: Task | undefined;
    service.createTask({ title: 'Second', description: 'Second description' }).subscribe((task) => {
      created = task;
    });

    expect(syncValue(service.submitting$)).toBe(true);
    const request = httpTesting.expectOne(baseUrl);
    expect(request.request.method).toBe('POST');
    request.flush(secondTask);

    expect(created).toEqual(secondTask);
    expect(syncValue(service.submitting$)).toBe(false);
    expect(syncValue(service.tasks$)).toEqual([secondTask, firstTask]);
  });

  it('rethrows create errors, records the message and resets submitting', () => {
    let caught: unknown;
    let completed = false;

    service.createTask({ title: '', description: '' }).subscribe({
      next: () => undefined,
      error: (error: unknown) => {
        caught = error;
      },
      complete: () => {
        completed = true;
      },
    });

    httpTesting
      .expectOne(baseUrl)
      .flush(
        {
          timestamp: '',
          status: 400,
          error: 'Bad Request',
          message: 'Title is required',
          path: baseUrl,
          fieldErrors: { title: 'Title is required' },
        },
        { status: 400, statusText: 'Bad Request' },
      );

    expect(caught).toBeTruthy();
    expect(completed).toBe(false);
    expect(syncValue(service.error$)).toBe('Title is required');
    expect(syncValue(service.submitting$)).toBe(false);
  });

  it('toggles task status immutably', () => {
    service.loadTasks();
    httpTesting.expectOne(baseUrl).flush([firstTask, secondTask]);

    service.toggleTaskStatus(firstTask);

    const request = httpTesting.expectOne(`${baseUrl}/task-1/status`);
    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toEqual({ completed: true });
    request.flush({ ...firstTask, completed: true });

    expect(syncValue(service.tasks$)).toEqual([{ ...firstTask, completed: true }, secondTask]);
    expect(syncValue(service.tasks$)[0]).not.toBe(firstTask);
  });

  it('records toggle errors', () => {
    service.loadTasks();
    httpTesting.expectOne(baseUrl).flush([firstTask]);

    service.toggleTaskStatus(firstTask);
    httpTesting
      .expectOne(`${baseUrl}/task-1/status`)
      .flush(
        { timestamp: '', status: 500, error: 'Error', message: 'Toggle failed', path: '' },
        { status: 500, statusText: 'Server Error' },
      );

    expect(syncValue(service.error$)).toBe('Toggle failed');
    expect(syncValue(service.tasks$)).toEqual([firstTask]);
  });

  it('deletes a task', () => {
    service.loadTasks();
    httpTesting.expectOne(baseUrl).flush([firstTask, secondTask]);

    service.deleteTask('task-1');

    const request = httpTesting.expectOne(`${baseUrl}/task-1`);
    expect(request.request.method).toBe('DELETE');
    request.flush(null);

    expect(syncValue(service.tasks$)).toEqual([secondTask]);
  });

  it('records delete errors', () => {
    service.loadTasks();
    httpTesting.expectOne(baseUrl).flush([firstTask, secondTask]);

    service.deleteTask('task-1');
    httpTesting
      .expectOne(`${baseUrl}/task-1`)
      .flush(
        { timestamp: '', status: 404, error: 'Not Found', message: 'Task not found', path: '' },
        { status: 404, statusText: 'Not Found' },
      );

    expect(syncValue(service.error$)).toBe('Task not found');
    expect(syncValue(service.tasks$)).toEqual([firstTask, secondTask]);
  });

  it('ignores a duplicate delete while pending and marks the task busy until completion', () => {
    service.loadTasks();
    httpTesting.expectOne(baseUrl).flush([firstTask, secondTask]);

    service.deleteTask('task-1');
    expect(syncValue(service.busyTaskIds$).has('task-1')).toBe(true);

    service.deleteTask('task-1');
    const request = httpTesting.expectOne(`${baseUrl}/task-1`);
    request.flush(null);

    expect(syncValue(service.busyTaskIds$).has('task-1')).toBe(false);
    expect(syncValue(service.tasks$)).toEqual([secondTask]);
  });

  it('unmarks a task as busy when delete fails', () => {
    service.loadTasks();
    httpTesting.expectOne(baseUrl).flush([firstTask]);

    service.deleteTask('task-1');
    expect(syncValue(service.busyTaskIds$).has('task-1')).toBe(true);

    httpTesting
      .expectOne(`${baseUrl}/task-1`)
      .flush(
        { timestamp: '', status: 500, error: 'Error', message: 'Delete failed', path: '' },
        { status: 500, statusText: 'Server Error' },
      );

    expect(syncValue(service.busyTaskIds$).has('task-1')).toBe(false);
    expect(syncValue(service.error$)).toBe('Delete failed');
  });

  it('ignores a duplicate toggle while pending and marks the task busy until completion', () => {
    service.loadTasks();
    httpTesting.expectOne(baseUrl).flush([firstTask, secondTask]);

    service.toggleTaskStatus(firstTask);
    expect(syncValue(service.busyTaskIds$).has('task-1')).toBe(true);

    service.toggleTaskStatus(firstTask);
    const request = httpTesting.expectOne(`${baseUrl}/task-1/status`);
    request.flush({ ...firstTask, completed: true });

    expect(syncValue(service.busyTaskIds$).has('task-1')).toBe(false);
    expect(syncValue(service.tasks$)).toEqual([{ ...firstTask, completed: true }, secondTask]);
  });

  it('clears the current error', () => {
    service.loadTasks();
    httpTesting
      .expectOne(baseUrl)
      .flush(
        { timestamp: '', status: 500, error: 'Error', message: 'Boom', path: '' },
        { status: 500, statusText: 'Server Error' },
      );

    expect(syncValue(service.error$)).toBe('Boom');
    service.clearError();
    expect(syncValue(service.error$)).toBeNull();
  });
});
