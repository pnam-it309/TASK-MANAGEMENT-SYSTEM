import axios, { AxiosInstance, AxiosError, InternalAxiosRequestConfig } from 'axios';
import { useAuthStore } from '@/stores/auth.store';
import { AppErrorHandler } from '@/shared/utils/error-handler';
import { v4 as uuidv4 } from 'uuid';
import router from '@/router';

// API Gateway Base URL
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const apiClient: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request Interceptor
apiClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const authStore = useAuthStore();
    if (authStore.accessToken) {
      config.headers.Authorization = `Bearer ${authStore.accessToken}`;
    }

    // Distributed Tracing Headers
    // X-Correlation-ID is common. Or use 'traceparent' if W3C standard compliant backend.
    const traceId = uuidv4();
    config.headers['X-Correlation-ID'] = traceId;
    config.headers['X-Request-ID'] = traceId;

    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

let isRefreshing = false;
let failedQueue: any[] = [];

const processQueue = (error: any, token: string | null = null) => {
  failedQueue.forEach((prom) => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });
  failedQueue = [];
};

// Response Interceptor
apiClient.interceptors.response.use(
  (response) => {
    return response.data; // Standardize response data
  },
  async (error: AxiosError) => {
    const originalRequest: any = error.config;
    
    // Handle 401 Unauthorized (Token Expired)
    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        return new Promise(function(resolve, reject) {
          failedQueue.push({ resolve, reject });
        }).then((token) => {
          originalRequest.headers['Authorization'] = 'Bearer ' + token;
          return apiClient(originalRequest);
        }).catch((err) => {
          return Promise.reject(err);
        });
      }

      originalRequest._retry = true;
      isRefreshing = true;

      const authStore = useAuthStore();

      try {
        await authStore.refreshTokenAction();
        // After refresh, update header and retry
        apiClient.defaults.headers.common['Authorization'] = 'Bearer ' + authStore.accessToken;
        originalRequest.headers['Authorization'] = 'Bearer ' + authStore.accessToken;
        
        processQueue(null, authStore.accessToken);
        return apiClient(originalRequest);
      } catch (err) {
        processQueue(err, null);
        authStore.logout(); // Force logout if refresh fails
        return Promise.reject(err);
      } finally {
        isRefreshing = false;
      }
    }

    // Global Error Handling
    AppErrorHandler.handle(error);

    return Promise.reject(error);
  }
);

export default apiClient;
