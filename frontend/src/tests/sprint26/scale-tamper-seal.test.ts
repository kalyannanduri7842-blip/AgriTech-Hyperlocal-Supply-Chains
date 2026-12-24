import { checkScaleTamperSeal } from '../../modules/sprint26/scale-tamper-seal';

describe('checkScaleTamperSeal', () => {
  it('passes valid scale_tamper_seal_val readings within [0, 0] overrides', () => {
    const res = checkScaleTamperSeal({ targetId: 'security-26-a', reading: 0.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 0 and validates bounds', () => {
    expect(checkScaleTamperSeal({ targetId: 'security-26-b', reading: 4.0 }).passed).toBe(false);
    expect(() => checkScaleTamperSeal({ targetId: '', reading: 0.0 })).toThrow('targetId');
    expect(() => checkScaleTamperSeal({ targetId: 'security-26-c', reading: -2 })).toThrow('scale_tamper_seal_val');
  });
});
