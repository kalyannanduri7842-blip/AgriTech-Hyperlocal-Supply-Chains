import { verifyPriceSpreadRatio } from '../../modules/sprint100/price-spread-ratio';

describe('verifyPriceSpreadRatio', () => {
  it('passes valid price_spread_ratio_val inside [12, 24] pct_gm', () => {
    const res = verifyPriceSpreadRatio({ subjectId: 'analytics-100-a', measured: 18.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 24 and invalid inputs', () => {
    expect(verifyPriceSpreadRatio({ subjectId: 'analytics-100-b', measured: 28.0 }).passed).toBe(false);
    expect(() => verifyPriceSpreadRatio({ subjectId: '', measured: 18.0 })).toThrow('subjectId');
    expect(() => verifyPriceSpreadRatio({ subjectId: 'analytics-100-c', measured: -3 })).toThrow('price_spread_ratio_val');
  });
});
