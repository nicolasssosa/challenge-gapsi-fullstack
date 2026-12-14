export interface Task {
  id: string;
  title: string;
  description: string;
  completed: boolean;
  createdDate: string;
  createdTime: string;
  createdAt: string;
}

export interface CreateTaskPayload {
  title: string;
  description: string;
}

export interface UpdateTaskStatusPayload {
  completed: boolean;
}
