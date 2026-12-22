import React, { useEffect, useState } from 'react';
import { Truck, Warehouse, Sprout, Plus } from 'lucide-react';
import { apiClient } from '../services/api';

export const FarmerWarehouseLogisticsView: React.FC<{ role: string }> = ({ role }) => {
  const [warehouses, setWarehouses] = useState<any[]>([]);
  const [batches, setBatches] = useState<any[]>([]);
  const [orders, setOrders] = useState<any[]>([]);
  const [farmers, setFarmers] = useState<any[]>([]);
  const [prodName, setProdName] = useState('');
  const [retailPrice, setRetailPrice] = useState(55);
  const [qty, setQty] = useState(120);
  const [msg, setMsg] = useState('');

  const load = async () => {
    const [w, b, o] = await Promise.all([
      apiClient.get('/marketplace/warehouses', { params: { lat: 18.52, lng: 73.85 } }),
      apiClient.get('/warehouse/batches'),
      apiClient.get('/orders'),
    ]);
    setWarehouses(w.data?.data || []);
    setBatches(b.data?.data || []);
    setOrders(o.data?.data || []);
    if (role === 'SUPER_ADMIN' || role === 'WAREHOUSE_MANAGER') {
      const f = await apiClient.get('/admin/farmers');
      setFarmers(f.data?.data || []);
    }
  };

  useEffect(() => { load(); }, []);

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-xl font-bold">Farmer Listings, Warehouse Batches & Dispatch Operations</h2>
        <p className="text-xs text-slate-400">Manage farm lots, cold-storage capacity, QR batch packaging & delivery proof transitions</p>
      </div>

      {msg && <div className="p-3 rounded-xl bg-emerald-500/10 border border-emerald-500/40 text-emerald-300 text-xs">{msg}</div>}

      {(role === 'FARMER' || role === 'SUPER_ADMIN') && (
        <form onSubmit={async (e) => {
          e.preventDefault();
          await apiClient.post('/farmer/products', {
            categoryId: 1, name: prodName, unitName: 'kg', retailPrice, wholesalePrice: Math.round(retailPrice * 0.8), availableQty: qty, organicFlag: true,
          });
          setProdName(''); setMsg('New harvest lot listed with QR traceability batch.'); load();
        }} className="bg-slate-900/80 border border-slate-800 rounded-xl p-4 flex flex-wrap gap-2 text-xs">
          <Sprout className="w-5 h-5 text-emerald-400 self-center" />
          <input required placeholder="Crop Name (e.g. Organic Red Onions)" value={prodName} onChange={(e) => setProdName(e.target.value)} className="flex-1 px-3 py-2 rounded-lg bg-slate-950 border border-slate-700" />
          <input type="number" value={retailPrice} onChange={(e) => setRetailPrice(Number(e.target.value))} className="w-24 px-2 py-2 rounded-lg bg-slate-950 border border-slate-700" />
          <input type="number" value={qty} onChange={(e) => setQty(Number(e.target.value))} className="w-24 px-2 py-2 rounded-lg bg-slate-950 border border-slate-700" />
          <button type="submit" className="px-4 py-2 rounded-lg bg-emerald-500 text-slate-950 font-semibold flex items-center gap-1"><Plus className="w-3.5 h-3.5" /> Publish Produce</button>
        </form>
      )}

      <div className="grid lg:grid-cols-2 gap-4">
        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-4 space-y-2 text-xs">
          <h3 className="text-sm font-semibold flex items-center gap-2"><Warehouse className="w-4 h-4 text-cyan-400" /> Cold-Storage Hubs & QR Batches</h3>
          {warehouses.map((w) => (
            <div key={w.id} className="p-2.5 rounded-lg bg-slate-950 border border-slate-800 flex justify-between">
              <span><strong>{w.name}</strong> ({w.city}) · {w.distanceKm} km</span>
              <span className="font-mono text-emerald-300">{w.capacityKg} kg cap</span>
            </div>
          ))}
          <div className="pt-2 border-t border-slate-800 space-y-1.5">
            {batches.slice(0, 5).map((b) => (
              <div key={b.id} className="p-2 rounded bg-slate-950/60 border border-slate-800 flex justify-between">
                <span>{b.batchCode} ({b.quantityKg} kg)</span>
                <code className="text-emerald-300">{b.qrToken}</code>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-4 space-y-2 text-xs">
          <h3 className="text-sm font-semibold flex items-center gap-2"><Truck className="w-4 h-4 text-amber-400" /> Logistics Dispatch Queue</h3>
          {orders.length === 0 ? <p className="text-slate-500">No active orders to dispatch yet — place an order from the Marketplace tab.</p> : orders.map((row) => (
            <div key={row.order.id} className="p-3 rounded-lg bg-slate-950 border border-slate-800 flex flex-wrap justify-between items-center gap-2">
              <div>
                <div className="font-mono font-bold text-emerald-300">{row.order.orderNumber}</div>
                <div className="text-slate-400">{row.assignment?.routeSummary} · Status: {row.assignment?.status}</div>
              </div>
              {row.assignment && row.assignment.status !== 'DELIVERED' && ['DELIVERY_PARTNER', 'WAREHOUSE_MANAGER', 'SUPER_ADMIN'].includes(role) && (
                <div className="flex gap-1.5">
                  <button onClick={async () => {
                    await apiClient.patch(`/deliveries/${row.assignment.id}/status`, { status: 'IN_TRANSIT', checkpointNote: 'Dispatched via cold van' });
                    load();
                  }} className="px-2.5 py-1 rounded bg-slate-800">Dispatch</button>
                  <button onClick={async () => {
                    await apiClient.patch(`/deliveries/${row.assignment.id}/status`, { status: 'DELIVERED', checkpointNote: 'Delivered safely', recipientName: 'Customer Verified' });
                    load();
                  }} className="px-2.5 py-1 rounded bg-emerald-500 text-slate-950 font-semibold">Proof Delivered</button>
                </div>
              )}
            </div>
          ))}
        </div>
      </div>

      {farmers.length > 0 && (
        <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-4 space-y-2 text-xs">
          <h3 className="text-sm font-semibold">Registered Farmers Verification</h3>
          {farmers.map((f) => (
            <div key={f.userId} className="p-2.5 rounded-lg bg-slate-950 border border-slate-800 flex justify-between items-center">
              <span><strong>{f.farmBusinessName}</strong> ({f.farmerName}) · {f.farmSizeAcres} acres</span>
              <span className="font-mono text-emerald-300">{f.verifiedStatus}</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
