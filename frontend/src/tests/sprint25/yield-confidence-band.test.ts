import { evaluateYieldConfidenceBand } from '../../modules/sprint25/yield-confidence-band';

describe('evaluateYieldConfidenceBand', () => {
  it('approves nominal yield_confidence_band_score values inside [0, 15] pct_err', () => {
    const ok = evaluateYieldConfidenceBand({ entityKey: 'forecasting-101', observedMetric: 7.5 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 15 and rejects negative inputs', () => {
    const over = evaluateYieldConfidenceBand({ entityKey: 'forecasting-102', observedMetric: 20.0 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateYieldConfidenceBand({ entityKey: '', observedMetric: 7.5 })).toThrow('entityKey');
    expect(() => evaluateYieldConfidenceBand({ entityKey: 'forecasting-103', observedMetric: -1 })).toThrow('yield_confidence_band_score');
  });
});
