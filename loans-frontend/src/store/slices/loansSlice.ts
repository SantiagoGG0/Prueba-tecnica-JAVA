import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { fetchLoans, createLoan, updateLoanStatus } from '../../api/loansApi';
import type { LoanPayload } from '../../api/loansApi';
import type { Loan } from '../../types';

interface LoansState {
  items: Loan[];
  loading: boolean;
  error: string | null;
}

const initialState: LoansState = {
  items: [],
  loading: false,
  error: null,
};

export const fetchLoansThunk = createAsyncThunk(
  'loans/fetch',
  async (_, { rejectWithValue }) => {
    try {
      return await fetchLoans();
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Error al cargar prestamos');
    }
  }
);

export const createLoanThunk = createAsyncThunk(
  'loans/create',
  async (data: LoanPayload, { rejectWithValue }) => {
    try {
      return await createLoan(data);
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Error al solicitar prestamo');
    }
  }
);

export const updateStatusThunk = createAsyncThunk(
  'loans/updateStatus',
  async ({ id, status }: { id: number; status: string }, { rejectWithValue }) => {
    try {
      return await updateLoanStatus(id, status);
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Error al actualizar estado');
    }
  }
);

const loansSlice = createSlice({
  name: 'loans',
  initialState,
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchLoansThunk.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchLoansThunk.fulfilled, (state, action) => {
        state.loading = false;
        state.items = action.payload;
      })
      .addCase(fetchLoansThunk.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload as string;
      })
      .addCase(createLoanThunk.fulfilled, (state, action) => {
        state.items.push(action.payload);
      })
      .addCase(createLoanThunk.rejected, (state, action) => {
        state.error = action.payload as string;
      })
      .addCase(updateStatusThunk.fulfilled, (state, action) => {
        const idx = state.items.findIndex(l => l.id === action.payload.id);
        if (idx !== -1) state.items[idx] = action.payload;
      });
  },
});

export default loansSlice.reducer;
