import React, { useEffect, useState } from 'react';
import { MapPin, ShoppingCart, CreditCard, PackageCheck, Leaf } from 'lucide-react';
import { useDispatch, useSelector } from 'react-redux';
import { apiClient } from '../services/api';
import { addToCart, clearCart } from '../store/authSlice';

export const MarketplaceCheckoutView: React.FC<{ role: string }> = ({ role }) => {
  const dispatch = useDispatch();
  const cart = useSelector((s: any) => s.auth.cart);
  const [products, setProducts] = useState<any[]>([]);
  const [orders, setOrders] = useState<any[]>([]);
  const [search, setSearch] = useState('');
  const [organicOnly, setOrganicOnly] = useState(false);
  const [deliveryCity, setDeliveryCity] = useState('Pune Central');
  const [statusMsg, setStatusMsg] = useState('');
  const [errMsg, setErrMsg] = useState('');

  const isWholesale = role === 'RETAILER_WHOLESALER';

  const load = async () => {
    const [m, o] = await Promise.all([
      apiClient.get('/marketplace/nearby', { params: { lat: 18.5204, lng: 73.8567, organicOnly: organicOnly || undefined, q: search || undefined } }),
      apiClient.get('/orders'),
    ]);
    setProducts(m.data?.data || []);
    setOrders(o.data?.data || []);
  };

  useEffect(() => { load(); }, [organicOnly]);

  const handleCheckoutAndPay = async () => {
    if (cart.length === 0) return;
    setStatusMsg(''); setErrMsg('');
    try {
      const ordRes = await apiClient.post('/orders/checkout', {
        items: cart.map((c: any) => ({ productId: c.productId, quantity: c.quantity })),
        deliveryCity,
        orderType: isWholesale ? 'WHOLESALE' : 'RETAIL',
      });
      const orderId = ordRes.data?.data?.order?.id;
      const payRes = await apiClient.post('/payments', {
        orderId,
        idempotencyKey: `ui-pay-${orderId}-${Date.now()}`,
        paymentMethod: isWholesale ? 'NETBANKING_SANDBOX' : 'UPI_SANDBOX',
      });
      dispatch(clearCart());
      setStatusMsg(`Order confirmed! Invoice ${payRes.data?.data?.invoice?.invoiceNumber} generated.`);
      load();
    } catch (err: any) {
      setErrMsg(err.response?.data?.message || 'Checkout rejected.');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap justify-between items-center gap-3">
        <div>
          <h2 className="text-xl font-bold">Hyperlocal Farm Marketplace & Transactional Checkout</h2>
          <p className="text-xs text-slate-400">Haversine nearby harvest discovery · Privacy-preserving zone labels · @Version oversell guard</p>
        </div>
        <div className="flex gap-2 items-center">
          <input placeholder="Search crops..." value={search} onChange={(e) => setSearch(e.target.value)} className="px-3 py-2 rounded-xl bg-slate-900 border border-slate-800 text-xs" />
          <label className="text-xs flex items-center gap-1.5 text-emerald-300">
            <input type="checkbox" checked={organicOnly} onChange={(e) => setOrganicOnly(e.target.checked)} /> Organic
          </label>
          <button onClick={load} className="px-3 py-2 rounded-xl bg-slate-800 text-xs font-semibold">Search</button>
        </div>
      </div>

      {statusMsg && <div className="p-3 rounded-xl bg-emerald-500/10 border border-emerald-500/40 text-emerald-300 text-xs">{statusMsg}</div>}
      {errMsg && <div className="p-3 rounded-xl bg-rose-500/10 border border-rose-500/40 text-rose-300 text-xs">{errMsg}</div>}

      <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-3">
        {products.map((p) => {
          const effectivePrice = isWholesale ? p.wholesalePrice : p.retailPrice;
          return (
            <div key={p.id} className="bg-slate-900/80 border border-slate-800 rounded-xl p-4 flex flex-col justify-between gap-3">
              <div>
                <div className="flex justify-between items-center text-[10px] mb-1">
                  <span className="px-2 py-0.5 rounded bg-slate-800 text-emerald-300">{p.categoryName}</span>
                  <span className="flex items-center gap-1 text-cyan-300"><MapPin className="w-3 h-3" /> {p.distanceKm} km</span>
                </div>
                <div className="font-semibold text-sm flex items-center gap-1.5">
                  {p.name}
                  {p.organicFlag && <Leaf className="w-3.5 h-3.5 text-emerald-400" />}
                </div>
                <div className="text-[11px] text-slate-400 mt-1">{p.farmName} · {p.approxZone}</div>
                <div className="text-xs font-mono text-emerald-300 mt-2">
                  ₹{effectivePrice}/{p.unitName} {isWholesale && <span className="text-[10px] text-amber-300">(Wholesale)</span>}
                </div>
                <div className="text-[11px] text-slate-400 mt-0.5">Stock: <strong>{p.availableQty} {p.unitName}</strong> · Grade {p.qualityGrade}</div>
              </div>
              <button
                onClick={() => dispatch(addToCart({
                  productId: p.id, name: p.name, unitPrice: p.retailPrice, wholesalePrice: p.wholesalePrice,
                  minWholesaleQty: p.minWholesaleQty, quantity: isWholesale ? Math.max(20, p.minWholesaleQty) : 2,
                }))}
                className="w-full py-2 rounded-lg bg-emerald-500 text-slate-950 text-xs font-semibold flex items-center justify-center gap-1.5"
              >
                <ShoppingCart className="w-3.5 h-3.5" /> Add {isWholesale ? 'Bulk Lot' : '2 ' + p.unitName}
              </button>
            </div>
          );
        })}
      </div>

      {cart.length > 0 && (
        <div className="bg-slate-900/90 border border-emerald-500/40 rounded-xl p-4 flex flex-wrap items-center justify-between gap-3">
          <div className="text-xs">
            <strong>Cart ({cart.length} items):</strong> {cart.map((c: any) => `${c.name} x${c.quantity}`).join(', ')}
          </div>
          <div className="flex items-center gap-2">
            <input value={deliveryCity} onChange={(e) => setDeliveryCity(e.target.value)} className="px-3 py-1.5 rounded-lg bg-slate-950 border border-slate-700 text-xs" />
            <button onClick={handleCheckoutAndPay} className="px-4 py-2 rounded-lg bg-emerald-500 text-slate-950 text-xs font-semibold flex items-center gap-1.5">
              <CreditCard className="w-3.5 h-3.5" /> Checkout & Sandbox Pay
            </button>
          </div>
        </div>
      )}

      <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-4">
        <h3 className="text-sm font-semibold mb-3 flex items-center gap-2"><PackageCheck className="w-4 h-4 text-emerald-400" /> Orders, Invoices & Delivery Tracking</h3>
        <div className="space-y-2 text-xs">
          {orders.map((row) => (
            <div key={row.order.id} className="p-3 rounded-xl bg-slate-950/70 border border-slate-800 flex flex-wrap justify-between gap-2">
              <div>
                <span className="font-mono font-bold text-emerald-300 mr-2">{row.order.orderNumber}</span>
                <span>{row.order.orderType} · ₹{row.order.totalAmount} · Route: {row.assignment?.routeSummary}</span>
              </div>
              <div className="flex gap-2 items-center">
                {row.invoice && <span className="font-mono text-cyan-300">{row.invoice.invoiceNumber}</span>}
                <span className="px-2 py-0.5 rounded bg-slate-800 font-semibold">{row.order.status}</span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
