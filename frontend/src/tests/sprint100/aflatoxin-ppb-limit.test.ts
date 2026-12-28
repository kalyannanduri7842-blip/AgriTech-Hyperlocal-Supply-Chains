import { verifyAflatoxinPpbLimit } from '../../modules/sprint100/aflatoxin-ppb-limit';

describe('verifyAflatoxinPpbLimit', () => {
  it('passes valid aflatoxin_ppb_limit_val inside [0, 15] ppb', () => {
    const res = verifyAflatoxinPpbLimit({ subjectId: 'quality-100-a', measured: 7.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 15 and invalid inputs', () => {
    expect(verifyAflatoxinPpbLimit({ subjectId: 'quality-100-b', measured: 19.0 }).passed).toBe(false);
    expect(() => verifyAflatoxinPpbLimit({ subjectId: '', measured: 7.5 })).toThrow('subjectId');
    expect(() => verifyAflatoxinPpbLimit({ subjectId: 'quality-100-c', measured: -3 })).toThrow('aflatoxin_ppb_limit_val');
  });
});
