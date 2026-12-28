import { verifyNpkUreaCap } from '../../modules/sprint100/npk-urea-cap';

describe('verifyNpkUreaCap', () => {
  it('passes valid npk_urea_cap_val inside [20, 180] kg_ha', () => {
    const res = verifyNpkUreaCap({ subjectId: 'farmers-100-a', measured: 100.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 180 and invalid inputs', () => {
    expect(verifyNpkUreaCap({ subjectId: 'farmers-100-b', measured: 220.0 }).passed).toBe(false);
    expect(() => verifyNpkUreaCap({ subjectId: '', measured: 100.0 })).toThrow('subjectId');
    expect(() => verifyNpkUreaCap({ subjectId: 'farmers-100-c', measured: -3 })).toThrow('npk_urea_cap_val');
  });
});
