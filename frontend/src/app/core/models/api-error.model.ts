export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string> | null;
}

export class AppHttpError extends Error {
  readonly status: number;
  readonly fieldErrors: Record<string, string> | null = null;

  constructor(
    message: string,
    status: number,
    fieldErrors: Record<string, string> | null = null,
  ) {
    super(message);
    this.name = 'AppHttpError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}
