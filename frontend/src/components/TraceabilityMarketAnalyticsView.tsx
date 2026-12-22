import React, { useEffect, useState } from 'react';
import { QrCode, TrendingUp, BarChart3, ShieldCheck, Info } from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts';
import { apiClient } from '../services/api';

export const TraceabilityMarketAnalyticsView: React.FC = () => {
  const [qrInput, setQrInput] = useState('QR-AGRI-TOMATO-001');
  const [trace, setTrace] = useState<any>(null);
  const [market, setMarket] = useState<any>(null);
  const [analytics, setAnalytics] = useState<any>(null);

  const scanQr = async (token = qrInput) => {
    const res = await apiClient.get(`/traceability/scan/${encodeURIComponent(token)}`);
    setTrace(res.data?.data);
  };

  useEffect(() => {
    scanQr('QR-AGRI-TOMATO-001');
    apiClient.get('/market-prices').then((r) => setMarket(r.data?.data));
    apiClient.get('/analytics/dashboard').then((r) => setAnalytics(r.data?.data));
  }, []);

  const k = analytics?.kpis || {};

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-2 lg:grid-cols-6 gap-3">
        {[
          { label: 'Verified Farmers', val: k.totalFarmers ?? 0 },
          { label: 'Produce Lots', val: k.totalProducts ?? 0 },
          { label: 'Total Orders', val: k.totalOrders ?? 0 },
          { label: 'GMV Revenue', val: `₹${k.totalRevenue ?? 0}` },
          { label: 'Cold Hubs', val: k.warehousesCount ?? 0 },
          { label: 'Low Stock Alerts', val: k.lowStockAlerts ?? 0 },
        ].map((c) => (
          <div key={c.label} className="bg-slate-900/80 border border-slate-800 rounded-xl p-4">
            <div className="text-xs text-slate-400">{c.label}</div>
            <div className="text-xl font-bold mt-1 text-emerald-300">{c.val}</div>
          </div>
        ))}
      </div>

      <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-5 space-y-4">
        <div className="flex flex-wrap justify-between items-center gap-2">
          <h3 className="text-base font-bold flex items-center gap-2"><QrCode className="w-4 h-4 text-emerald-400" /> Farm-to-Customer QR Traceability Lookup</h3>
          <div className="flex gap-2">
            {['QR-AGRI-TOMATO-001', 'QR-AGRI-MANGO-002'].map((tok) => (
              <button key={tok} onClick={() => { setQrInput(tok); scanQr(tok); }} className="px-2.5 py-1 rounded bg-slate-800 text-[11px] font-mono text-emerald-300">
                {tok}
              </button>
            ))}
          </div>
        </div>

        <div className="flex gap-2">
          <input value={qrInput} onChange={(e) => setQrInput(e.target.value)} className="flex-1 px-3 py-2 rounded-xl bg-slate-950 border border-slate-700 text-xs font-mono" />
          <button onClick={() => scanQr()} className="px-4 py-2 rounded-xl bg-emerald-500 text-slate-950 text-xs font-semibold">Scan Batch QR</button>
        </div>

        {trace && (
          <div className="p-4 rounded-xl bg-slate-950 border border-slate-800 text-xs space-y-2">
            <div className="flex justify-between font-semibold text-sm">
              <span>{trace.productName} ({trace.batchCode})</span>
              <span className="text-emerald-300 font-mono">{trace.qrToken}</span>
            </div>
            <div>Origin: <strong>{trace.farmName}</strong> ({trace.farmDistrict}) · Hub: <strong>{trace.warehouse}</strong></div>
            <div>Harvested: {trace.harvestDate} · Packaged: {trace.packagedDate}</div>
            <div>Journey: {trace.journeySummary}</div>
            {(trace.qualityRecords || []).map((q: any) => (
              <div key={q.id} className="p-2 rounded bg-slate-900 border border-slate-800 flex justify-between">
                <span>Grade {q.grade}: {q.inspectorNotes}</span>
                <span className={`font-bold ${q.inspectionStatus === 'INSPECTOR_VERIFIED' ? 'text-emerald-400' : 'text-amber-300'}`}>
                  <ShieldCheck className="w-3.5 h-3.5 inline mr-1" />{q.inspectionStatus}
                </span>
              </div>
            ))}
            <div className="text-[11px] text-cyan-300 flex items-center gap-1.5 pt-1">
              <Info className="w-3.5 h-3.5" /> {trace.verificationDisclaimer}
            </div>
          </div>
        )}
      </div>

      <div className="grid lg:grid-cols-2 gap-4">
        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-4 space-y-3">
          <h3 className="text-sm font-semibold flex items-center gap-2"><TrendingUp className="w-4 h-4 text-amber-400" /> Crop Market Intelligence</h3>
          {(market?.sources || []).map((s: any) => (
            <div key={s.id} className="p-2.5 rounded-lg bg-amber-500/10 border border-amber-500/30 text-[11px] text-amber-200">
              <strong>Source: {s.sourceName}</strong> ({s.isLiveApi ? 'LIVE API' : 'SAMPLE DEMO FEED'}) — {s.disclaimer}
            </div>
          ))}
          <div className="space-y-2 text-xs">
            {(market?.prices || []).map((p: any) => (
              <div key={p.id} className="p-2.5 rounded-lg bg-slate-950 border border-slate-800 flex justify-between">
                <div><strong>{p.cropName}</strong> · {p.mandiRegion}</div>
                <div className="font-mono text-emerald-300">Modal ₹{p.modalPrice} ({p.unitLabel}) · {p.demandTrend}</div>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-4">
          <h3 className="text-sm font-semibold mb-3 flex items-center gap-2"><BarChart3 className="w-4 h-4 text-emerald-400" /> Supply Volume by Category (kg)</h3>
          <div className="h-56">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={analytics?.categoryStats || []}>
                <XAxis dataKey="category" stroke="#94a3b8" fontSize={11} />
                <YAxis stroke="#94a3b8" fontSize={11} />
                <Tooltip contentStyle={{ background: '#0f172a', border: '1px solid #1e293b', borderRadius: 8 }} />
                <Bar dataKey="supplyKg" fill="#10b981" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>
    </div>
  );
};
