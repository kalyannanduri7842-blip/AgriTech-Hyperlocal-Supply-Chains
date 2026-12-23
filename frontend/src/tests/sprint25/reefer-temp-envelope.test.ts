import { evaluateReeferTempEnvelope } from '../../modules/sprint25/reefer-temp-envelope';

describe('evaluateReeferTempEnvelope', () => {
  it('approves nominal reefer_temp_envelope_score values inside [2, 8] C', () => {
    const ok = evaluateReeferTempEnvelope({ entityKey: 'coldstorage-101', observedMetric: 5.0 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 8 and rejects negative inputs', () => {
    const over = evaluateReeferTempEnvelope({ entityKey: 'coldstorage-102', observedMetric: 13.0 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateReeferTempEnvelope({ entityKey: '', observedMetric: 5.0 })).toThrow('entityKey');
    expect(() => evaluateReeferTempEnvelope({ entityKey: 'coldstorage-103', observedMetric: -1 })).toThrow('reefer_temp_envelope_score');
  });
});
