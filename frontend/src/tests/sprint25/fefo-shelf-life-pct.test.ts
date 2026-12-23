import { evaluateFefoShelfLifePct } from '../../modules/sprint25/fefo-shelf-life-pct';

describe('evaluateFefoShelfLifePct', () => {
  it('approves nominal fefo_shelf_life_pct_score values inside [65, 100] pct_life', () => {
    const ok = evaluateFefoShelfLifePct({ entityKey: 'inventory-101', observedMetric: 82.5 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 100 and rejects negative inputs', () => {
    const over = evaluateFefoShelfLifePct({ entityKey: 'inventory-102', observedMetric: 108.75 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateFefoShelfLifePct({ entityKey: '', observedMetric: 82.5 })).toThrow('entityKey');
    expect(() => evaluateFefoShelfLifePct({ entityKey: 'inventory-103', observedMetric: -1 })).toThrow('fefo_shelf_life_pct_score');
  });
});
