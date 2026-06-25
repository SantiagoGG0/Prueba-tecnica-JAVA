import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { fetchLoansThunk, updateStatusThunk } from '../store/slices/loansSlice';
import { logout } from '../store/slices/authSlice';
import type { AppDispatch, RootState } from '../store';
import StatusBadge from '../components/StatusBadge';
import type { LoanStatus } from '../types';

export default function AdminDashboard() {
  const dispatch = useDispatch<AppDispatch>();
  const navigate = useNavigate();
  const { email } = useSelector((s: RootState) => s.auth);
  const { items, loading } = useSelector((s: RootState) => s.loans);

  useEffect(() => {
    dispatch(fetchLoansThunk());
  }, [dispatch]);

  const handleLogout = () => {
    dispatch(logout());
    navigate('/login');
  };

  const approve = (id: number) => dispatch(updateStatusThunk({ id, status: 'APPROVED' }));
  const reject  = (id: number) => dispatch(updateStatusThunk({ id, status: 'REJECTED' }));

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-2xl mx-auto px-4 py-8">
        <div className="flex items-center justify-between mb-8">
          <h1 className="text-2xl font-bold text-gray-900">Hola, {email}</h1>
          <button
            onClick={handleLogout}
            className="text-sm border border-gray-900 rounded-lg px-4 py-1.5 hover:bg-gray-900 hover:text-white transition-colors cursor-pointer"
          >
            Cerrar Sesión
          </button>
        </div>

        <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
          <h2 className="font-bold text-gray-900 mb-5">Gestionar Solicitudes de Préstamos</h2>

          {loading && <p className="text-sm text-gray-400">Cargando...</p>}
          {!loading && items.length === 0 && (
            <p className="text-sm text-gray-400">No hay solicitudes registradas.</p>
          )}

          <div className="space-y-3">
            {items.map(loan => (
              <div key={loan.id} className="border border-gray-100 rounded-lg p-4">
                <div className="flex items-center justify-between mb-3">
                  <span className="text-sm text-gray-700">
                    Usuario: {loan.userEmail} — Monto: ${loan.amount.toLocaleString()} — Estado:
                  </span>
                  <StatusBadge status={loan.status as LoanStatus} />
                </div>

                {loan.status === 'PENDING' && (
                  <div className="flex gap-2 mt-2">
                    <button
                      onClick={() => approve(loan.id)}
                      className="bg-gray-900 text-white text-sm rounded-lg px-4 py-1.5 hover:bg-gray-700 transition-colors cursor-pointer"
                    >
                      Aprobar
                    </button>
                    <button
                      onClick={() => reject(loan.id)}
                      className="bg-red-500 text-white text-sm rounded-lg px-4 py-1.5 hover:bg-red-600 transition-colors cursor-pointer"
                    >
                      Rechazar
                    </button>
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
