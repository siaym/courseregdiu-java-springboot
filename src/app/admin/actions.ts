export interface AdminActionResult<T = void> {
  success: boolean;
  data?: T;
  error?: string;
}
