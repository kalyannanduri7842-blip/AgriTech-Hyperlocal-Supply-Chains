import { evaluateDrySpellTrigger } from '../../modules/sprint25/dry-spell-trigger';

describe('evaluateDrySpellTrigger', () => {
  it('approves nominal dry_spell_trigger_score values inside [10, 45] dry_days', () => {
    const ok = evaluateDrySpellTrigger({ entityKey: 'insurance-101', observedMetric: 27.5 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 45 and rejects negative inputs', () => {
    const over = evaluateDrySpellTrigger({ entityKey: 'insurance-102', observedMetric: 53.75 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateDrySpellTrigger({ entityKey: '', observedMetric: 27.5 })).toThrow('entityKey');
    expect(() => evaluateDrySpellTrigger({ entityKey: 'insurance-103', observedMetric: -1 })).toThrow('dry_spell_trigger_score');
  });
});
