import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import router from '@/router';

interface User {
  id: string;
  username: string;
  email: string;
  roles: string[];
}

interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
}

export const useAuthStore = defineStore('auth', () => {
  // State
  const user = ref<User | null>(null);
  const accessToken = ref<string | null>(localStorage.getItem('accessToken'));
  const refreshToken = ref<string | null>(localStorage.getItem('refreshToken'));

  // Getters
  const isAuthenticated = computed(() => !!accessToken.value);
  const hasRole = (role: string) => user.value?.roles.includes(role);

  // Actions
  function setTokens(access: string, refresh: string) {
    accessToken.value = access;
    refreshToken.value = refresh;
    localStorage.setItem('accessToken', access);
    localStorage.setItem('refreshToken', refresh);
  }

  function clearAuth() {
    user.value = null;
    accessToken.value = null;
    refreshToken.value = null;
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
  }

  async function login(credentials: any) {
    // Mock Login Logic
    const mockUser: User = {
        id: '1',
        username: credentials.username || 'admin',
        email: 'admin@example.com',
        roles: ['ADMIN', 'USER', 'MANAGER']
    };
    
    // Set dummy tokens
    setTokens('mock-access-token', 'mock-refresh-token');
    user.value = mockUser;
    
    // Return true or user
    return mockUser;
  }

  async function refreshTokenAction() {
    if (!refreshToken.value) throw new Error('No refresh token');
    
    // Call API Refresh
    // const response = await api.auth.refresh({ token: refreshToken.value });
    // setTokens(response.accessToken, response.refreshToken);
    
    // Mock implementation for skeleton
    console.log('Refreshing token...');
    return Promise.resolve(true); 
  }

  function logout() {
    clearAuth();
    router.push({ name: 'Login' });
  }

  return {
    user,
    accessToken,
    refreshToken,
    isAuthenticated,
    hasRole,
    setTokens,
    login,
    refreshTokenAction,
    logout
  };
});
