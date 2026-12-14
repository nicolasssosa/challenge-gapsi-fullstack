import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { environment } from '../../../../environments/environment';
import { Task } from '../../../core/models/task.model';
import { TaskApiService } from './task-api.service';

describe('TaskApiService', () => {
  const baseUrl = `${environment.apiBaseUrl}/tasks`;
  let service: TaskApiService;
  let httpTesting: HttpTestingController;

  const sampleTask: Task = {
    id: 'task-1',
    title: 'Write tests',
    description: 'Cover the service',
    completed: false,
    createdDate: '2026-01-01',
    createdTime: '10:00:00',
    createdAt: '2026-01-01T10:00:00Z',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(TaskApiService);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('fetches all tasks', () => {
    let result: Task[] | undefined;

    service.getTasks().subscribe((tasks) => {
      result = tasks;
    });

    const request = httpTesting.expectOne(baseUrl);
    expect(request.request.method).toBe('GET');
    request.flush([sampleTask]);

    expect(result).toEqual([sampleTask]);
  });

  it('creates a task', () => {
    let result: Task | undefined;

    service.createTask({ title: 'New', description: 'Desc' }).subscribe((task) => {
      result = task;
    });

    const request = httpTesting.expectOne(baseUrl);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ title: 'New', description: 'Desc' });
    request.flush(sampleTask);

    expect(result).toEqual(sampleTask);
  });

  it('updates task status', () => {
    let result: Task | undefined;

    service.updateTaskStatus('task-1', { completed: true }).subscribe((task) => {
      result = task;
    });

    const request = httpTesting.expectOne(`${baseUrl}/task-1/status`);
    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toEqual({ completed: true });
    request.flush({ ...sampleTask, completed: true });

    expect(result).toEqual({ ...sampleTask, completed: true });
  });

  it('deletes a task', () => {
    let completed = false;

    service.deleteTask('task-1').subscribe({
      complete: () => {
        completed = true;
      },
    });

    const request = httpTesting.expectOne(`${baseUrl}/task-1`);
    expect(request.request.method).toBe('DELETE');
    request.flush(null);

    expect(completed).toBe(true);
  });
});
