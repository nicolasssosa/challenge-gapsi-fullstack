import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BehaviorSubject, Observable, of } from 'rxjs';
import { App } from './app';
import { CreateTaskPayload, Task } from './core/models/task.model';
import { TaskStoreService } from './features/tasks/services/task-store.service';

const firstTask: Task = {
  id: 'task-1',
  title: 'Buy milk',
  description: 'Two liters',
  completed: false,
  createdDate: '2026-01-02',
  createdTime: '10:30:00',
  createdAt: '2026-01-02T10:30:00Z',
};

const secondTask: Task = {
  id: 'task-2',
  title: 'Walk dog',
  description: 'Evening walk',
  completed: true,
  createdDate: '2026-01-03',
  createdTime: '11:00:00',
  createdAt: '2026-01-03T11:00:00Z',
};

class MockTaskStoreService {
  readonly tasksSubject = new BehaviorSubject<Task[]>([firstTask, secondTask]);
  readonly loadingSubject = new BehaviorSubject<boolean>(false);
  readonly submittingSubject = new BehaviorSubject<boolean>(false);
  readonly errorSubject = new BehaviorSubject<string | null>(null);
  readonly busyTaskIdsSubject = new BehaviorSubject<ReadonlySet<string>>(new Set());

  readonly tasks$ = this.tasksSubject.asObservable();
  readonly busyTaskIds$ = this.busyTaskIdsSubject.asObservable();
  readonly loading$ = this.loadingSubject.asObservable();
  readonly submitting$ = this.submittingSubject.asObservable();
  readonly error$ = this.errorSubject.asObservable();
  readonly totalCount$ = new BehaviorSubject<number>(2).asObservable();
  readonly pendingCount$ = new BehaviorSubject<number>(1).asObservable();
  readonly completedCount$ = new BehaviorSubject<number>(1).asObservable();

  loadTasks = vi.fn();
  createTask = vi.fn((payload: CreateTaskPayload): Observable<Task> => of({ ...firstTask, ...payload }));
  toggleTaskStatus = vi.fn();
  deleteTask = vi.fn();
  clearError = vi.fn(() => this.errorSubject.next(null));
}

describe('App', () => {
  let fixture: ComponentFixture<App>;
  let component: App;
  let store: MockTaskStoreService;

  beforeEach(async () => {
    store = new MockTaskStoreService();

    await TestBed.configureTestingModule({
      imports: [App],
      providers: [{ provide: TaskStoreService, useValue: store }],
    }).compileComponents();

    fixture = TestBed.createComponent(App);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('loads tasks on init', () => {
    expect(store.loadTasks).toHaveBeenCalledTimes(1);
  });

  it('renders the header and summary pills', () => {
    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('h1')?.textContent).toContain('Gestor de Tareas');

    const pills = Array.from(element.querySelectorAll('.summary-pill')).map((pill) =>
      pill.textContent?.replace(/\s+/g, ' ').trim(),
    );
    expect(pills).toEqual(['Total 2', 'Pendientes 1', 'Completadas 1']);
  });

  it('shows the error banner and retries via loadTasks', () => {
    store.errorSubject.next('Load failed');
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.error-banner')?.textContent).toContain('Load failed');

    const retryButton = element.querySelector('.error-banner__retry') as HTMLButtonElement;
    retryButton.click();
    expect(store.loadTasks).toHaveBeenCalledTimes(2);
  });

  it('dismisses the error banner via clearError', () => {
    store.errorSubject.next('Load failed');
    fixture.detectChanges();

    const dismissButton = fixture.nativeElement.querySelector('.error-banner__dismiss') as HTMLButtonElement;
    dismissButton.click();
    fixture.detectChanges();

    expect(store.clearError).toHaveBeenCalledTimes(1);
    expect(fixture.nativeElement.querySelector('.error-banner')).toBeNull();
  });

  it('creates a task and resets the form on success', () => {
    const titleInput = fixture.nativeElement.querySelector(
      'input[formcontrolname="title"]',
    ) as HTMLInputElement;
    const descriptionInput = fixture.nativeElement.querySelector(
      'textarea[formcontrolname="description"]',
    ) as HTMLTextAreaElement;

    titleInput.value = '  New task  ';
    titleInput.dispatchEvent(new Event('input'));
    descriptionInput.value = '  New description  ';
    descriptionInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    const form = fixture.nativeElement.querySelector('form') as HTMLFormElement;
    form.dispatchEvent(new Event('submit'));
    fixture.detectChanges();

    expect(store.createTask).toHaveBeenCalledWith({
      title: 'New task',
      description: 'New description',
    });
    expect(titleInput.value).toBe('');
    expect(descriptionInput.value).toBe('');
  });

  it('delegates toggle and delete events to the store', () => {
    component.handleToggleTask(firstTask);
    expect(store.toggleTaskStatus).toHaveBeenCalledWith(firstTask);

    component.handleDeleteTask('task-1');
    expect(store.deleteTask).toHaveBeenCalledWith('task-1');
  });

  it('re-renders the list from the store tasks stream', () => {
    store.tasksSubject.next([firstTask]);
    fixture.detectChanges();

    const items = fixture.nativeElement.querySelectorAll('app-task-item');
    expect(items.length).toBe(1);
  });
});
