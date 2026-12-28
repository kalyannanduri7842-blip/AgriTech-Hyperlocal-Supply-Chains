import { verifyGrainSiloCo2 } from '../../modules/sprint100/grain-silo-co2';

describe('verifyGrainSiloCo2', () => {
  it('passes valid grain_silo_co2_val inside [350, 900] ppm', () => {
    const res = verifyGrainSiloCo2({ subjectId: 'inventory-100-a', measured: 625.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 900 and invalid inputs', () => {
    expect(verifyGrainSiloCo2({ subjectId: 'inventory-100-b', measured: 1037.5 }).passed).toBe(false);
    expect(() => verifyGrainSiloCo2({ subjectId: '', measured: 625.0 })).toThrow('subjectId');
    expect(() => verifyGrainSiloCo2({ subjectId: 'inventory-100-c', measured: -3 })).toThrow('grain_silo_co2_val');
  });
});
