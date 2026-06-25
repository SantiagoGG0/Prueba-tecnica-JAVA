import api from './axiosInstance';
import type { Loan } from '../types';

export interface LoanPayload {
  amount: number;
  termMonths: number;
}

export const fetchLoans = () =>
  api.get<Loan[]>('/loans').then(r => r.data);

export const createLoan = (data: LoanPayload) =>
  api.post<Loan>('/loans', data).then(r => r.data);

export const updateLoanStatus = (id: number, status: string) =>
  api.patch<Loan>(`/loans/${id}/status`, { status }).then(r => r.data);
