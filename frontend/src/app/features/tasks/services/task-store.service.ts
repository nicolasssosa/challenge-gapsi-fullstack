import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, Observable, map, tap } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';
import { throwError } from 'rxjs';
import { CreateTaskPayload, Task } from '../../../core/models/task.model';
import { TaskApiService } from './task-api.service';

@Injectable({ providedIn: 'root' })
export class TaskStoreService {
  private readonly taskApiService = inject(TaskApiService);

  private readonly tasksSubject = new BehaviorSubject<Task[]>([]);
  private readonly loadingSubject = new BehaviorSubject<boolean>(false);
  private readonly submittingSubject = new BehaviorSubject<boolean>(false);
  private readonly errorSubject = new BehaviorSubject<string | null>(null);
  private readonly busyTaskIdsSubject = new BehaviorSubject<ReadonlySet<string>>(new Set());

  readonly tasks$: Observable<Task[]> = this.tasksSubject.asObservable();
  readonly loading$: Observable<boolean> = this.loadingSubject.asObservable();
  readonly submitting$: Observable<boolean> = this.submittingSubject.asObservable();
  readonly error$: Observable<string | null> = this.errorSubject.asObservable();
  readonly busyTaskIds$: Observable<ReadonlySet<string>> = this.busyTaskIdsSubject.asObservable();

  readonly totalCount$: Observable<number> = this.tasks$.pipe(
    map((tasks) => tasks.length),
  );
  readonly completedCount$: Observable<number> = this.tasks$.pipe(
    map((tasks) => tasks.filter((task) => task.completed).length),
  );
  readonly pendingCount$: Observable<number> = this.tasks$.pipe(
    map((tasks) => tasks.filter((task) => !task.completed).length),
  );

  loadTasks(): void {
    this.loadingSubject.next(true);
    this.errorSubject.next(null);

    this.taskApiService
      .getTasks()
      .pipe(
        finalize(() => this.loadingSubject.next(false)),
        catchError((error: unknown) => {
          this.errorSubject.next(this.extractErrorMessage(error));
          return throwError(() => error);
        }),
      )
      .subscribe({
        next: (tasks) => this.tasksSubject.next(tasks),
        error: () => undefined,
      });
  }

  createTask(payload: CreateTaskPayload): Observable<Task> {
    this.submittingSubject.next(true);
    this.errorSubject.next(null);

    return this.taskApiService.createTask(payload).pipe(
      tap((createdTask) => {
        this.tasksSubject.next([createdTask, ...this.tasksSubject.value]);
      }),
      catchError((error: unknown) => {
        this.errorSubject.next(this.extractErrorMessage(error));
        return throwError(() => error);
      }),
      finalize(() => this.submittingSubject.next(false)),
    );
  }

  toggleTaskStatus(task: Task): void {
    if (this.busyTaskIdsSubject.value.has(task.id)) {
      return;
    }

    this.errorSubject.next(null);
    this.markTaskBusy(task.id);

    this.taskApiService
      .updateTaskStatus(task.id, { completed: !task.completed })
      .pipe(finalize(() => this.unmarkTaskBusy(task.id)))
      .subscribe({
        next: (updatedTask) => {
          const tasks = this.tasksSubject.value.map((currentTask) =>
            currentTask.id === updatedTask.id ? updatedTask : currentTask,
          );
          this.tasksSubject.next(tasks);
        },
        error: (error: unknown) => {
          this.errorSubject.next(this.extractErrorMessage(error));
        },
      });
  }

  deleteTask(id: string): void {
    if (this.busyTaskIdsSubject.value.has(id)) {
      return;
    }

    this.errorSubject.next(null);
    this.markTaskBusy(id);

    this.taskApiService
      .deleteTask(id)
      .pipe(finalize(() => this.unmarkTaskBusy(id)))
      .subscribe({
        next: () => {
          const tasks = this.tasksSubject.value.filter((task) => task.id !== id);
          this.tasksSubject.next(tasks);
        },
        error: (error: unknown) => {
          this.errorSubject.next(this.extractErrorMessage(error));
        },
      });
  }

  clearError(): void {
    this.errorSubject.next(null);
  }

  private markTaskBusy(id: string): void {
    const nextBusyTaskIds = new Set(this.busyTaskIdsSubject.value);
    nextBusyTaskIds.add(id);
    this.busyTaskIdsSubject.next(nextBusyTaskIds);
  }

  private unmarkTaskBusy(id: string): void {
    const nextBusyTaskIds = new Set(this.busyTaskIdsSubject.value);
    nextBusyTaskIds.delete(id);
    this.busyTaskIdsSubject.next(nextBusyTaskIds);
  }

  private extractErrorMessage(error: unknown): string {
    if (error instanceof Error && error.message) {
      return error.message;
    }

    return 'Ocurrió un error inesperado.';
  }
}
