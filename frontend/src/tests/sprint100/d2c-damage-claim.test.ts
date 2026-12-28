import { verifyD2cDamageClaim } from '../../modules/sprint100/d2c-damage-claim';

describe('verifyD2cDamageClaim', () => {
  it('passes valid d2c_damage_claim_val inside [0, 1.8] pct_claim', () => {
    const res = verifyD2cDamageClaim({ subjectId: 'marketplace-100-a', measured: 0.9 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 1.8 and invalid inputs', () => {
    expect(verifyD2cDamageClaim({ subjectId: 'marketplace-100-b', measured: 5.8 }).passed).toBe(false);
    expect(() => verifyD2cDamageClaim({ subjectId: '', measured: 0.9 })).toThrow('subjectId');
    expect(() => verifyD2cDamageClaim({ subjectId: 'marketplace-100-c', measured: -3 })).toThrow('d2c_damage_claim_val');
  });
});
