import { evaluateQrLookupLatency } from '../../modules/sprint25/qr-lookup-latency';

describe('evaluateQrLookupLatency', () => {
  it('approves nominal qr_lookup_latency_score values inside [5, 180] ms', () => {
    const ok = evaluateQrLookupLatency({ entityKey: 'traceability-101', observedMetric: 92.5 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 180 and rejects negative inputs', () => {
    const over = evaluateQrLookupLatency({ entityKey: 'traceability-102', observedMetric: 223.75 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateQrLookupLatency({ entityKey: '', observedMetric: 92.5 })).toThrow('entityKey');
    expect(() => evaluateQrLookupLatency({ entityKey: 'traceability-103', observedMetric: -1 })).toThrow('qr_lookup_latency_score');
  });
});
