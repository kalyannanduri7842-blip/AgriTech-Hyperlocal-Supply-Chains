import React, { useState } from 'react';
import { motion } from 'framer-motion';
import { Sprout, ArrowRight, LogIn, UserPlus, AlertCircle } from 'lucide-react';
import { useDispatch } from 'react-redux';
import { apiClient } from '../services/api';
import { setAuth } from '../store/authSlice';

const DEMO_ROLES = [
  { role: 'SUPER_ADMIN', label: 'Super Admin', email: 'superadmin@agriconnect.demo', desc: 'Verify farmers, commissions, platform analytics & audits' },
  { role: 'FARMER', label: 'Farmer / Producer', email: 'farmer@agriconnect.demo', desc: 'Publish produce lots, track settlements & farm batches' },
  { role: 'CUSTOMER', label: 'Hyperlocal Customer', email: 'customer@agriconnect.demo', desc: 'Nearby harvest search, cart, payment & QR traceability' },
  { role: 'RETAILER_WHOLESALER', label: 'Retailer / Wholesaler', email: 'retailer@agriconnect.demo', desc: 'Bulk wholesale rates, procurement & invoices' },
  { role: 'DELIVERY_PARTNER', label: 'Delivery Partner', email: 'delivery@agriconnect.demo', desc: 'Route dispatch, transit updates & proof of delivery' },
  { role: 'WAREHOUSE_MANAGER', label: 'Warehouse Manager', email: 'warehouse@agriconnect.demo', desc: 'Cold-chain stock movements, batches & capacity' },
];

export const LoginPage: React.FC = () => {
  const dispatch = useDispatch();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [email, setEmail] = useState('customer@agriconnect.demo');
  const [password, setPassword] = useState('AgriConnect@1234');
  const [fullName, setFullName] = useState('');
  const [roleName, setRoleName] = useState('CUSTOMER');
  const [farmOrBusinessName, setFarmOrBusinessName] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(''); setLoading(true);
    try {
      const endpoint = mode === 'login' ? '/auth/login' : '/auth/register';
      const payload = mode === 'login' ? { email, password } : { fullName, email, password, roleName, farmOrBusinessName };
      const res = await apiClient.post(endpoint, payload);
      const data = res.data?.data;
      if (data?.accessToken) dispatch(setAuth({ accessToken: data.accessToken, user: data.user }));
    } catch (err: any) {
      setError(err.response?.data?.message || 'Authentication failed.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 flex items-center justify-center p-4 bg-[radial-gradient(ellipse_at_top,_var(--tw-gradient-stops))] from-emerald-950/40 via-slate-950 to-slate-950">
      <div className="w-full max-w-5xl grid md:grid-cols-5 gap-6">
        <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} className="md:col-span-2 bg-slate-900/90 border border-slate-800 rounded-2xl p-6">
          <div className="flex items-center gap-3 mb-4">
            <div className="p-2.5 rounded-xl bg-emerald-500/20 text-emerald-400 border border-emerald-500/30">
              <Sprout className="w-6 h-6" />
            </div>
            <div>
              <h1 className="text-xl font-bold tracking-tight">AGRICONNECT</h1>
              <p className="text-xs text-slate-400">AgriTech & Hyperlocal Supply Chain</p>
            </div>
          </div>

          <div className="text-[11px] font-semibold uppercase tracking-wider text-emerald-400 mb-2">Role Demo Accounts (AgriConnect@1234)</div>
          <div className="space-y-2 max-h-[380px] overflow-auto pr-1">
            {DEMO_ROLES.map((r) => (
              <button
                key={r.role}
                type="button"
                onClick={() => { setMode('login'); setEmail(r.email); setPassword('AgriConnect@1234'); setError(''); }}
                className={`w-full text-left p-2.5 rounded-xl border transition ${
                  email === r.email ? 'bg-emerald-500/15 border-emerald-500/60' : 'bg-slate-950/60 border-slate-800 hover:border-slate-700'
                }`}
              >
                <div className="flex justify-between items-center">
                  <span className="text-xs font-semibold">{r.label}</span>
                  <span className="text-[10px] font-mono px-1.5 py-0.5 rounded bg-slate-800 text-emerald-300">{r.role}</span>
                </div>
                <div className="text-[11px] text-slate-400">{r.email}</div>
                <div className="text-[10px] text-slate-500 mt-0.5">{r.desc}</div>
              </button>
            ))}
          </div>
        </motion.div>

        <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} className="md:col-span-3 bg-slate-900/90 border border-slate-800 rounded-2xl p-6 md:p-8 flex flex-col justify-center">
          <div className="flex gap-2 mb-6 border-b border-slate-800 pb-3">
            <button onClick={() => setMode('login')} className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold ${mode === 'login' ? 'bg-emerald-500 text-slate-950' : 'text-slate-400'}`}>Sign In</button>
            <button onClick={() => setMode('register')} className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold ${mode === 'register' ? 'bg-emerald-500 text-slate-950' : 'text-slate-400'}`}>Register Account</button>
          </div>
          {error && (
            <div className="mb-4 p-3 rounded-xl bg-rose-500/10 border border-rose-500/40 text-rose-300 text-xs flex items-center gap-2">
              <AlertCircle className="w-4 h-4 shrink-0" /><span>{error}</span>
            </div>
          )}
          <form onSubmit={submit} className="space-y-4">
            {mode === 'register' && (
              <>
                <input required placeholder="Full Name" value={fullName} onChange={(e) => setFullName(e.target.value)} className="w-full px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-sm" />
                <div className="grid sm:grid-cols-2 gap-3">
                  <select value={roleName} onChange={(e) => setRoleName(e.target.value)} className="px-3 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-sm">
                    <option value="CUSTOMER">Customer</option>
                    <option value="FARMER">Farmer</option>
                    <option value="RETAILER_WHOLESALER">Retailer / Wholesaler</option>
                    <option value="DELIVERY_PARTNER">Delivery Partner</option>
                  </select>
                  <input placeholder="Farm or Business Name" value={farmOrBusinessName} onChange={(e) => setFarmOrBusinessName(e.target.value)} className="px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-sm" />
                </div>
              </>
            )}
            <input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} className="w-full px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-sm" />
            <input type="password" required minLength={8} value={password} onChange={(e) => setPassword(e.target.value)} className="w-full px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-sm" />
            <button type="submit" disabled={loading} className="w-full py-2.5 rounded-xl bg-emerald-500 hover:bg-emerald-400 text-slate-950 font-semibold text-sm flex items-center justify-center gap-2">
              {mode === 'login' ? <LogIn className="w-4 h-4" /> : <UserPlus className="w-4 h-4" />}
              {loading ? 'Processing...' : mode === 'login' ? 'Access Supply Chain Portal' : 'Create Account'}
              <ArrowRight className="w-4 h-4" />
            </button>
          </form>
        </motion.div>
      </div>
    </div>
  );
};
