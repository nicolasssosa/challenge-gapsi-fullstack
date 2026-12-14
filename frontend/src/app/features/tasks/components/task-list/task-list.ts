import { ScrollingModule } from '@angular/cdk/scrolling';
import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { Task } from '../../../../core/models/task.model';
import { TaskItem } from '../task-item/task-item';

@Component({
  selector: 'app-task-list',
  standalone: true,
  imports: [ScrollingModule, TaskItem],
  templateUrl: './task-list.html',
  styleUrl: './task-list.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TaskList {
  @Input() tasks: Task[] = [];
  @Input() loading = false;
  @Input() busyTaskIds: ReadonlySet<string> = new Set();
  @Output() toggleStatus = new EventEmitter<Task>();
  @Output() deleteTask = new EventEmitter<string>();

  trackByTaskId(_index: number, task: Task): string {
    return task.id;
  }

  onToggleStatus(task: Task): void {
    this.toggleStatus.emit(task);
  }

  onDeleteTask(id: string): void {
    this.deleteTask.emit(id);
  }
}
