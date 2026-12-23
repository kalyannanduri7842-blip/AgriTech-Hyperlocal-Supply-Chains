import { evaluateCrateDepositEscrow } from '../../modules/sprint25/crate-deposit-escrow';

describe('evaluateCrateDepositEscrow', () => {
  it('approves nominal crate_deposit_escrow_score values inside [1, 50] cycles', () => {
    const ok = evaluateCrateDepositEscrow({ entityKey: 'hubs-101', observedMetric: 25.5 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 50 and rejects negative inputs', () => {
    const over = evaluateCrateDepositEscrow({ entityKey: 'hubs-102', observedMetric: 62.25 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateCrateDepositEscrow({ entityKey: '', observedMetric: 25.5 })).toThrow('entityKey');
    expect(() => evaluateCrateDepositEscrow({ entityKey: 'hubs-103', observedMetric: -1 })).toThrow('crate_deposit_escrow_score');
  });
});
