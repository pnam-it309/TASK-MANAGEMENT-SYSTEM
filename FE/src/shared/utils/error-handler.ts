import { AxiosError } from 'axios';
import { showToast } from '@/shared/components/GlobalFeedback';
import { logger } from './logger';

export class AppErrorHandler {
  static handle(error: any) {
    if (this.isAxiosError(error)) {
      this.handleHttpError(error);
    } else {
      this.handleGenericError(error);
    }
  }

  private static isAxiosError(error: any): error is AxiosError {
    return error.isAxiosError === true;
  }

  private static handleHttpError(error: AxiosError) {
    const status = error.response?.status;
    const data: any = error.response?.data;
    const message = data?.message || error.message || 'An unknown error occurred';

    switch (status) {
      case 400:
        showToast(`Bad Request: ${message}`, 'error');
        break;
      case 401:
        showToast('Session expired. Please login again.', 'warning');
        // Redirect logic handled in Interceptor or Router Guard usually
        break;
      case 403:
        showToast('You do not have permission to perform this action.', 'error');
        break;
      case 404:
        showToast('Resource not found.', 'warning');
        break;
      case 500:
        showToast('Server error. Please try again later.', 'error');
        break;
      default:
        // Network Error or other
        if (error.code === 'ERR_NETWORK') {
            showToast('Network Error. Please check your connection.', 'error');
            logger.error('Network Error detected', error);
        } else {
            showToast(`Error: ${message}`, 'error');
            logger.warn(`API Error: ${status}`, { message, data });
        }
    }
  }

  private static handleGenericError(error: any) {
    logger.error('Global Unhandled Error:', error);
    showToast('An unexpected error occurred.', 'error');
  }
}
