import { evaluateOtifDeliveryRate } from '../../modules/sprint25/otif-delivery-rate';

describe('evaluateOtifDeliveryRate', () => {
  it('approves nominal otif_delivery_rate_score values inside [92, 100] pct', () => {
    const ok = evaluateOtifDeliveryRate({ entityKey: 'analytics-101', observedMetric: 96.0 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 100 and rejects negative inputs', () => {
    const over = evaluateOtifDeliveryRate({ entityKey: 'analytics-102', observedMetric: 105.0 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateOtifDeliveryRate({ entityKey: '', observedMetric: 96.0 })).toThrow('entityKey');
    expect(() => evaluateOtifDeliveryRate({ entityKey: 'analytics-103', observedMetric: -1 })).toThrow('otif_delivery_rate_score');
  });
});
