import { AsyncPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnInit, inject } from '@angular/core';
import { CreateTaskPayload, Task } from './core/models/task.model';
import { TaskForm } from './features/tasks/components/task-form/task-form';
import { TaskList } from './features/tasks/components/task-list/task-list';
import { TaskStoreService } from './features/tasks/services/task-store.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [AsyncPipe, TaskForm, TaskList],
  templateUrl: './app.html',
  styleUrl: './app.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class App implements OnInit {
  readonly taskStore = inject(TaskStoreService);
  readonly emptyBusySet: ReadonlySet<string> = new Set();

  ngOnInit(): void {
    this.taskStore.loadTasks();
  }

  handleCreateTask(payload: CreateTaskPayload, taskForm: TaskForm): void {
    this.taskStore.createTask(payload).subscribe({
      next: () => {
        taskForm.resetForm();
      },
      error: () => undefined,
    });
  }

  handleToggleTask(task: Task): void {
    this.taskStore.toggleTaskStatus(task);
  }

  handleDeleteTask(id: string): void {
    this.taskStore.deleteTask(id);
  }

  handleRetry(): void {
    this.taskStore.loadTasks();
  }

  handleDismissError(): void {
    this.taskStore.clearError();
  }
}
