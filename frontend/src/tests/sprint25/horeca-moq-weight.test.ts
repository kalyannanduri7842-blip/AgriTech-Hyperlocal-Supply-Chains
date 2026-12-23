import { evaluateHorecaMoqWeight } from '../../modules/sprint25/horeca-moq-weight';

describe('evaluateHorecaMoqWeight', () => {
  it('approves nominal horeca_moq_weight_score values inside [10, 500] kg', () => {
    const ok = evaluateHorecaMoqWeight({ entityKey: 'marketplace-101', observedMetric: 255.0 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 500 and rejects negative inputs', () => {
    const over = evaluateHorecaMoqWeight({ entityKey: 'marketplace-102', observedMetric: 622.5 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateHorecaMoqWeight({ entityKey: '', observedMetric: 255.0 })).toThrow('entityKey');
    expect(() => evaluateHorecaMoqWeight({ entityKey: 'marketplace-103', observedMetric: -1 })).toThrow('horeca_moq_weight_score');
  });
});
