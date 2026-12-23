import { evaluateUpiSettlementSla } from '../../modules/sprint25/upi-settlement-sla';

describe('evaluateUpiSettlementSla', () => {
  it('approves nominal upi_settlement_sla_score values inside [1, 24] hours', () => {
    const ok = evaluateUpiSettlementSla({ entityKey: 'payouts-101', observedMetric: 12.5 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 24 and rejects negative inputs', () => {
    const over = evaluateUpiSettlementSla({ entityKey: 'payouts-102', observedMetric: 29.75 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateUpiSettlementSla({ entityKey: '', observedMetric: 12.5 })).toThrow('entityKey');
    expect(() => evaluateUpiSettlementSla({ entityKey: 'payouts-103', observedMetric: -1 })).toThrow('upi_settlement_sla_score');
  });
});
