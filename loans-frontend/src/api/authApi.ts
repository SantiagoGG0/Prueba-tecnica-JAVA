import api from './axiosInstance';

export interface LoginPayload {
  email: string;
  password: string;
}

export interface LoginResult {
  token: string;
  email: string;
  role: string;
}

export const login = (data: LoginPayload) =>
  api.post<LoginResult>('/auth/login', data).then(r => r.data);
