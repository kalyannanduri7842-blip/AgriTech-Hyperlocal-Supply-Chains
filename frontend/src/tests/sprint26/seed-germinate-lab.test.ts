import { checkSeedGerminateLab } from '../../modules/sprint26/seed-germinate-lab';

describe('checkSeedGerminateLab', () => {
  it('passes valid seed_germinate_lab_val readings within [85, 100] pct_germ', () => {
    const res = checkSeedGerminateLab({ targetId: 'inventory-26-a', reading: 92.5 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 100 and validates bounds', () => {
    expect(checkSeedGerminateLab({ targetId: 'inventory-26-b', reading: 104.0 }).passed).toBe(false);
    expect(() => checkSeedGerminateLab({ targetId: '', reading: 92.5 })).toThrow('targetId');
    expect(() => checkSeedGerminateLab({ targetId: 'inventory-26-c', reading: -2 })).toThrow('seed_germinate_lab_val');
  });
});
