import { evaluateEvTrikeRouteKm } from '../../modules/sprint25/ev-trike-route-km';

describe('evaluateEvTrikeRouteKm', () => {
  it('approves nominal ev_trike_route_km_score values inside [1, 35] km', () => {
    const ok = evaluateEvTrikeRouteKm({ entityKey: 'dispatch-101', observedMetric: 18.0 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 35 and rejects negative inputs', () => {
    const over = evaluateEvTrikeRouteKm({ entityKey: 'dispatch-102', observedMetric: 43.5 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateEvTrikeRouteKm({ entityKey: '', observedMetric: 18.0 })).toThrow('entityKey');
    expect(() => evaluateEvTrikeRouteKm({ entityKey: 'dispatch-103', observedMetric: -1 })).toThrow('ev_trike_route_km_score');
  });
});
