import React, { useState } from 'react';
import { Sprout, Store, Truck, QrCode, LogOut, Sun, Moon } from 'lucide-react';
import { useDispatch, useSelector } from 'react-redux';
import { logout, toggleTheme } from '../store/authSlice';
import { MarketplaceCheckoutView } from '../components/MarketplaceCheckoutView';
import { FarmerWarehouseLogisticsView } from '../components/FarmerWarehouseLogisticsView';
import { TraceabilityMarketAnalyticsView } from '../components/TraceabilityMarketAnalyticsView';

export const AgriConnectWorkspace: React.FC = () => {
  const dispatch = useDispatch();
  const { user, darkMode } = useSelector((s: any) => s.auth);
  const role: string = user?.roles?.[0] || 'CUSTOMER';
  const defaultTab = ['FARMER', 'WAREHOUSE_MANAGER', 'DELIVERY_PARTNER'].includes(role) ? 'supply' : 'market';
  const [tab, setTab] = useState<'market' | 'supply' | 'trace'>(defaultTab);

  return (
    <div className={`min-h-screen flex ${darkMode ? 'bg-slate-950 text-slate-100' : 'bg-slate-100 text-slate-900'}`}>
      <aside className="w-64 shrink-0 bg-slate-900 text-slate-100 border-r border-slate-800 flex flex-col justify-between p-4">
        <div>
          <div className="flex items-center gap-2.5 px-1 mb-6">
            <div className="p-2 rounded-xl bg-emerald-500/20 text-emerald-400 border border-emerald-500/30">
              <Sprout className="w-5 h-5" />
            </div>
            <div>
              <div className="font-bold text-sm tracking-tight">AGRICONNECT</div>
              <div className="text-[10px] font-mono text-emerald-400">{role}</div>
            </div>
          </div>

          <nav className="space-y-1">
            {[
              { id: 'market', label: 'Hyperlocal Marketplace', icon: Store },
              { id: 'supply', label: 'Farms, Warehouse & Logistics', icon: Truck },
              { id: 'trace', label: 'QR Trace & Market Intel', icon: QrCode },
            ].map((item) => {
              const Icon = item.icon;
              return (
                <button
                  key={item.id}
                  onClick={() => setTab(item.id as any)}
                  className={`w-full flex items-center gap-2.5 px-3 py-2.5 rounded-xl text-xs font-medium transition ${
                    tab === item.id ? 'bg-emerald-500 text-slate-950 font-semibold' : 'text-slate-300 hover:bg-slate-800'
                  }`}
                >
                  <Icon className="w-4 h-4" /> {item.label}
                </button>
              );
            })}
          </nav>
        </div>

        <div className="space-y-2 pt-4 border-t border-slate-800">
          <div className="px-1 text-[11px] text-slate-400 truncate">{user?.email}</div>
          <div className="flex gap-2">
            <button onClick={() => dispatch(toggleTheme())} className="flex-1 px-3 py-2 rounded-xl bg-slate-800 text-xs flex items-center justify-center gap-1.5">
              {darkMode ? <Sun className="w-3.5 h-3.5 text-amber-400" /> : <Moon className="w-3.5 h-3.5" />}
              {darkMode ? 'Light' : 'Dark'}
            </button>
            <button onClick={() => dispatch(logout())} className="flex-1 px-3 py-2 rounded-xl bg-rose-500/15 text-rose-300 text-xs flex items-center justify-center gap-1.5">
              <LogOut className="w-3.5 h-3.5" /> Logout
            </button>
          </div>
        </div>
      </aside>

      <main className="flex-1 p-6 md:p-8 overflow-auto">
        {tab === 'market' && <MarketplaceCheckoutView role={role} />}
        {tab === 'supply' && <FarmerWarehouseLogisticsView role={role} />}
        {tab === 'trace' && <TraceabilityMarketAnalyticsView />}
      </main>
    </div>
  );
};
