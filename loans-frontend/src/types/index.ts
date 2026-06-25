export type LoanStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

export interface Loan {
  id: number;
  amount: number;
  termMonths: number;
  status: LoanStatus;
  userId: number;
  userEmail: string;
  createdAt: string;
}
