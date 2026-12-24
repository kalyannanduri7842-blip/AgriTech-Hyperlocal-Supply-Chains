import { checkD2cCutoffLead } from '../../modules/sprint26/d2c-cutoff-lead';

describe('checkD2cCutoffLead', () => {
  it('passes valid d2c_cutoff_lead_val readings within [8, 48] hours', () => {
    const res = checkD2cCutoffLead({ targetId: 'marketplace-26-a', reading: 28.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 48 and validates bounds', () => {
    expect(checkD2cCutoffLead({ targetId: 'marketplace-26-b', reading: 58.0 }).passed).toBe(false);
    expect(() => checkD2cCutoffLead({ targetId: '', reading: 28.0 })).toThrow('targetId');
    expect(() => checkD2cCutoffLead({ targetId: 'marketplace-26-c', reading: -2 })).toThrow('d2c_cutoff_lead_val');
  });
});
