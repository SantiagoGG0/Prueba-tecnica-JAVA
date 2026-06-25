import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { fetchLoansThunk, createLoanThunk } from '../store/slices/loansSlice';
import { logout } from '../store/slices/authSlice';
import type { AppDispatch, RootState } from '../store';
import StatusBadge from '../components/StatusBadge';
import type { LoanStatus } from '../types';

const schema = z.object({
  amount: z
    .number({ invalid_type_error: 'Ingrese un monto valido' })
    .min(1, 'Monto debe ser mayor a 0'),
  termMonths: z
    .number({ invalid_type_error: 'Ingrese un plazo valido' })
    .min(1, 'Plazo minimo 1 mes'),
});

type FormData = z.infer<typeof schema>;

export default function UserDashboard() {
  const dispatch = useDispatch<AppDispatch>();
  const navigate = useNavigate();
  const { email } = useSelector((s: RootState) => s.auth);
  const { items, loading, error } = useSelector((s: RootState) => s.loans);

  const { register, handleSubmit, reset, formState: { errors } } = useForm<FormData>({
    resolver: zodResolver(schema),
  });

  useEffect(() => {
    dispatch(fetchLoansThunk());
  }, [dispatch]);

  const onSubmit = async (data: FormData) => {
    const res = await dispatch(createLoanThunk(data));
    if (createLoanThunk.fulfilled.match(res)) reset();
  };

  const handleLogout = () => {
    dispatch(logout());
    navigate('/login');
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-xl mx-auto px-4 py-8">
        <div className="flex items-center justify-between mb-6">
          <p className="font-semibold text-gray-800">Bienvenido, {email}</p>
          <button
            onClick={handleLogout}
            className="text-sm border border-gray-900 rounded-lg px-4 py-1.5 hover:bg-gray-900 hover:text-white transition-colors cursor-pointer"
          >
            Cerrar Sesión
          </button>
        </div>

        {/* solicitud prestamo */}
        <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6 mb-4">
          <h2 className="font-bold text-gray-900 mb-1">Solicitar Préstamo</h2>
          <p className="text-sm text-gray-500 mb-4">Ingrese el monto que desea solicitar</p>

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-3">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Monto</label>
              <input
                {...register('amount', { valueAsNumber: true })}
                type="number"
                placeholder="Monto"
                className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-gray-800"
              />
              {errors.amount && (
                <p className="text-red-500 text-xs mt-1">{errors.amount.message}</p>
              )}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Plazo (meses)</label>
              <input
                {...register('termMonths', { valueAsNumber: true })}
                type="number"
                placeholder="Ej: 12"
                className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-gray-800"
              />
              {errors.termMonths && (
                <p className="text-red-500 text-xs mt-1">{errors.termMonths.message}</p>
              )}
            </div>

            {error && <p className="text-red-500 text-sm">{error}</p>}

            <button
              type="submit"
              disabled={loading}
              className="bg-gray-900 text-white rounded-lg px-5 py-2 text-sm font-semibold hover:bg-gray-700 transition-colors disabled:opacity-60 cursor-pointer"
            >
              Solicitar
            </button>
          </form>
        </div>

        {/* lista prestamos */}
        <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
          <h2 className="font-bold text-gray-900 mb-4">Mis Préstamos</h2>

          {loading && <p className="text-sm text-gray-400">Cargando...</p>}
          {!loading && items.length === 0 && (
            <p className="text-sm text-gray-400">No tienes préstamos registrados.</p>
          )}

          <ul className="space-y-2">
            {items.map(loan => (
              <li key={loan.id} className="flex items-center justify-between text-sm text-gray-700">
                <span>
                  Monto: ${loan.amount.toLocaleString()} — {loan.termMonths} meses
                </span>
                <StatusBadge status={loan.status as LoanStatus} />
              </li>
            ))}
          </ul>
        </div>
      </div>
    </div>
  );
}
