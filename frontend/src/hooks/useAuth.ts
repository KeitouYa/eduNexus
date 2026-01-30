import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '@/store/authStore';
import { authApi, type LoginRequest } from '@/api/auth.api';
import { getRoleDefaultRoute } from '@/router/routes';
import type { User } from '@/types/auth';

export const useAuth = () => {
  const navigate = useNavigate();
  const { user, isAuthenticated, setAuth, logout: storeLogout } = useAuthStore();
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const login = async (data: LoginRequest) => {
    setIsLoading(true);
    setError(null);

    try {
      const response = await authApi.login(data);

      if (response.status === 0 && response.data) {
        const { user, accessToken, refreshToken } = response.data;
        setAuth(user as User, accessToken, refreshToken);

        // Navigate to role-specific home page
        const defaultRoute = getRoleDefaultRoute(user.role);
        navigate(defaultRoute, { replace: true });

        return { success: true };
      } else {
        setError(response.msg || 'Sign in failed');
        return { success: false, message: response.msg };
      }
    } catch (err: any) {
      const message = err.response?.data?.msg || 'Sign in failed. Please try again.';
      setError(message);
      return { success: false, message };
    } finally {
      setIsLoading(false);
    }
  };

  const logout = async () => {
    try {
      await authApi.logout();
    } catch (err) {
      // Ignore logout API errors
    } finally {
      storeLogout();
      navigate('/login', { replace: true });
    }
  };

  return {
    user,
    isAuthenticated,
    isLoading,
    error,
    login,
    logout,
    clearError: () => setError(null),
  };
};
