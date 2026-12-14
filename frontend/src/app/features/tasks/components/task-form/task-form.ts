import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output, signal } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { CreateTaskPayload } from '../../../../core/models/task.model';

const nonBlankValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const value = control.value;
  if (typeof value !== 'string') {
    return null;
  }
  return value.trim().length === 0 ? { blank: true } : null;
};

@Component({
  selector: 'app-task-form',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './task-form.html',
  styleUrl: './task-form.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TaskForm {
  private readonly formBuilder = new FormBuilder();

  @Input() submitting = false;
  @Output() taskCreate = new EventEmitter<CreateTaskPayload>();

  readonly submitted = signal(false);

  readonly form = this.formBuilder.group({
    title: ['', [Validators.required, nonBlankValidator, Validators.maxLength(120)]],
    description: ['', [Validators.required, nonBlankValidator, Validators.maxLength(500)]],
  });

  onSubmit(): void {
    if (this.form.invalid) {
      this.submitted.set(true);
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    this.taskCreate.emit({
      title: (raw.title ?? '').trim(),
      description: (raw.description ?? '').trim(),
    });
  }

  resetForm(): void {
    this.form.reset({ title: '', description: '' });
    this.submitted.set(false);
  }
}
