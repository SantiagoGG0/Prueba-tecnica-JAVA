import type { LoanStatus } from '../types';

const styles: Record<LoanStatus, string> = {
  PENDING:  'bg-yellow-100 text-yellow-800 border-yellow-200',
  APPROVED: 'bg-green-100  text-green-800  border-green-200',
  REJECTED: 'bg-red-100    text-red-800    border-red-200',
};

const labels: Record<LoanStatus, string> = {
  PENDING:  'pendiente',
  APPROVED: 'aprobado',
  REJECTED: 'rechazado',
};

export default function StatusBadge({ status }: { status: LoanStatus }) {
  return (
    <span className={`inline-block border px-2.5 py-0.5 rounded-full text-xs font-semibold ${styles[status]}`}>
      {labels[status]}
    </span>
  );
}
