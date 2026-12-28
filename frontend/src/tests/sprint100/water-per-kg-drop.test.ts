import { verifyWaterPerKgDrop } from '../../modules/sprint100/water-per-kg-drop';

describe('verifyWaterPerKgDrop', () => {
  it('passes valid water_per_kg_drop_val inside [40, 450] l_per_kg', () => {
    const res = verifyWaterPerKgDrop({ subjectId: 'sustain-100-a', measured: 245.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 450 and invalid inputs', () => {
    expect(verifyWaterPerKgDrop({ subjectId: 'sustain-100-b', measured: 552.5 }).passed).toBe(false);
    expect(() => verifyWaterPerKgDrop({ subjectId: '', measured: 245.0 })).toThrow('subjectId');
    expect(() => verifyWaterPerKgDrop({ subjectId: 'sustain-100-c', measured: -3 })).toThrow('water_per_kg_drop_val');
  });
});
