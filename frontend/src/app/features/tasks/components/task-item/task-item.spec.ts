import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Task } from '../../../../core/models/task.model';
import { TaskItem } from './task-item';

const baseTask: Task = {
  id: 'task-1',
  title: 'Buy milk',
  description: 'Two liters',
  completed: false,
  createdDate: '02-jan-26',
  createdTime: '10:30',
  createdAt: '2026-01-02T10:30:00Z',
};

describe('TaskItem', () => {
  let fixture: ComponentFixture<TaskItem>;
  let component: TaskItem;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TaskItem],
    }).compileComponents();

    fixture = TestBed.createComponent(TaskItem);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('task', { ...baseTask });
    fixture.detectChanges();
  });

  it('renders all task fields', () => {
    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.task-item__id')?.textContent).toContain('task-1');
    expect(element.querySelector('.task-item__title')?.textContent).toContain('Buy milk');
    expect(element.querySelector('.task-item__description')?.textContent).toContain('Two liters');
    expect(element.querySelector('.task-item__date')?.textContent).toContain('02-jan-26');
    expect(element.querySelector('.task-item__time')?.textContent).toContain('10:30');
    expect(element.querySelector('.task-item__checkbox')?.getAttribute('aria-label')).toBe('Cambiar estado de Buy milk');
    expect(element.querySelector('.task-item__delete')?.textContent).toContain('Eliminar');
  });

  it('does not render the description element when description is empty', () => {
    fixture.componentRef.setInput('task', { ...baseTask, description: '' });
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.task-item__description')).toBeNull();
  });

  it('applies completed class when task is completed', () => {
    fixture.componentRef.setInput('task', { ...baseTask, completed: true });
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.task-item--completed')).toBeTruthy();
  });

  it('does not apply completed class when task is pending', () => {
    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.task-item--completed')).toBeNull();
  });

  it('emits toggleStatus when checkbox changes', () => {
    const toggled: Task[] = [];
    component.toggleStatus.subscribe((task) => toggled.push(task));

    const checkbox = fixture.nativeElement.querySelector('input[type="checkbox"]') as HTMLInputElement;
    expect(checkbox.checked).toBe(false);
    checkbox.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    expect(toggled).toEqual([baseTask]);
  });

  it('exposes full text through title tooltips', () => {
    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.task-item__title')?.getAttribute('title')).toBe('Buy milk');
    expect(element.querySelector('.task-item__description')?.getAttribute('title')).toBe('Two liters');
  });

  it('disables checkbox and delete button when busy', () => {
    fixture.componentRef.setInput('busy', true);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    const checkbox = element.querySelector('.task-item__checkbox') as HTMLInputElement;
    const button = element.querySelector('.task-item__delete') as HTMLButtonElement;

    expect(checkbox.disabled).toBe(true);
    expect(button.disabled).toBe(true);
  });

  it('emits deleteTask with the task id when delete is clicked', () => {
    const deleted: string[] = [];
    component.deleteTask.subscribe((id) => deleted.push(id));

    const button = fixture.nativeElement.querySelector('.task-item__delete') as HTMLButtonElement;
    button.click();
    fixture.detectChanges();

    expect(deleted).toEqual(['task-1']);
  });
});
