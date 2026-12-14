import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Task } from '../../../../core/models/task.model';
import { TaskList } from './task-list';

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

describe('TaskList', () => {
  let fixture: ComponentFixture<TaskList>;
  let component: TaskList;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TaskList],
    }).compileComponents();

    fixture = TestBed.createComponent(TaskList);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('shows the loading state when loading with no tasks', () => {
    fixture.componentRef.setInput('loading', true);
    fixture.componentRef.setInput('tasks', []);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.task-list__loading')).toBeTruthy();
    expect(element.querySelector('.task-list__empty')).toBeNull();
    expect(element.querySelector('cdk-virtual-scroll-viewport')).toBeNull();
  });

  it('shows the empty state when not loading and no tasks exist', () => {
    fixture.componentRef.setInput('loading', false);
    fixture.componentRef.setInput('tasks', []);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.task-list__empty')).toBeTruthy();
    expect(element.querySelector('.task-list__loading')).toBeNull();
    expect(element.querySelector('cdk-virtual-scroll-viewport')).toBeNull();
  });

  it('renders the virtual scroll viewport when tasks exist', () => {
    fixture.componentRef.setInput('tasks', [firstTask, secondTask]);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('cdk-virtual-scroll-viewport')).toBeTruthy();
    expect(element.querySelector('.task-list__empty')).toBeNull();
  });

  it('forwards toggleStatus events from task items', () => {
    const toggled: Task[] = [];
    component.toggleStatus.subscribe((task) => toggled.push(task));

    component.onToggleStatus(firstTask);

    expect(toggled).toEqual([firstTask]);
  });

  it('forwards deleteTask events from task items', () => {
    const deleted: string[] = [];
    component.deleteTask.subscribe((id) => deleted.push(id));

    component.onDeleteTask('task-1');

    expect(deleted).toEqual(['task-1']);
  });
});
