import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CreateTaskPayload } from '../../../../core/models/task.model';
import { TaskForm } from './task-form';

describe('TaskForm', () => {
  let fixture: ComponentFixture<TaskForm>;
  let component: TaskForm;

  const setInputValue = (selector: string, value: string): void => {
    const input = fixture.nativeElement.querySelector(selector) as HTMLInputElement | HTMLTextAreaElement;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  };

  const submitForm = (): void => {
    const form = fixture.nativeElement.querySelector('form') as HTMLFormElement;
    form.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TaskForm],
    }).compileComponents();

    fixture = TestBed.createComponent(TaskForm);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('shows validation errors and does not emit on empty submit', () => {
    const emitted: CreateTaskPayload[] = [];
    component.taskCreate.subscribe((payload) => emitted.push(payload));

    submitForm();

    const errors = fixture.nativeElement.querySelectorAll('.task-form__error');
    expect(errors.length).toBe(1);
    expect(emitted).toEqual([]);
  });

  it('shows validation errors and does not emit when title is whitespace only', () => {
    const emitted: CreateTaskPayload[] = [];
    component.taskCreate.subscribe((payload) => emitted.push(payload));

    setInputValue('input[formcontrolname="title"]', '   ');
    setInputValue('textarea[formcontrolname="description"]', '   ');
    fixture.detectChanges();
    submitForm();

    const errors = fixture.nativeElement.querySelectorAll('.task-form__error');
    expect(errors.length).toBe(1);
    expect(emitted).toEqual([]);
  });

  it('emits trimmed payload on valid submit', () => {
    const emitted: CreateTaskPayload[] = [];
    component.taskCreate.subscribe((payload) => emitted.push(payload));

    setInputValue('input[formcontrolname="title"]', '  Buy milk  ');
    setInputValue('textarea[formcontrolname="description"]', '  Two liters  ');
    fixture.detectChanges();
    submitForm();

    expect(emitted).toEqual([{ title: 'Buy milk', description: 'Two liters' }]);
  });

  it('emits an empty description when it is omitted', () => {
    const emitted: CreateTaskPayload[] = [];
    component.taskCreate.subscribe((payload) => emitted.push(payload));

    setInputValue('input[formcontrolname="title"]', '  Buy milk  ');
    fixture.detectChanges();
    submitForm();

    expect(emitted).toEqual([{ title: 'Buy milk', description: '' }]);
  });

  it('rejects values above the maximum length', () => {
    const emitted: CreateTaskPayload[] = [];
    component.taskCreate.subscribe((payload) => emitted.push(payload));

    setInputValue('input[formcontrolname="title"]', 'a'.repeat(121));
    setInputValue('textarea[formcontrolname="description"]', 'b'.repeat(501));
    fixture.detectChanges();
    submitForm();

    expect(fixture.nativeElement.querySelectorAll('.task-form__error').length).toBe(2);
    expect(emitted).toEqual([]);
  });

  it('disables the submit button while submitting', () => {
    fixture.componentRef.setInput('submitting', true);
    fixture.detectChanges();

    const button = fixture.nativeElement.querySelector('button[type="submit"]') as HTMLButtonElement;
    expect(button.disabled).toBe(true);
  });

  it('resets the form and clears errors via resetForm', () => {
    setInputValue('input[formcontrolname="title"]', '  Buy milk  ');
    setInputValue('textarea[formcontrolname="description"]', '  Two liters  ');
    fixture.detectChanges();
    submitForm();
    component.resetForm();
    fixture.detectChanges();

    expect(component.form.controls.title.value).toBe('');
    expect(component.form.controls.description.value).toBe('');
    expect(fixture.nativeElement.querySelectorAll('.task-form__error').length).toBe(0);
  });
});
