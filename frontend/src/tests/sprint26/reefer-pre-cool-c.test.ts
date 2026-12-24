import { checkReeferPreCoolC } from '../../modules/sprint26/reefer-pre-cool-c';

describe('checkReeferPreCoolC', () => {
  it('passes valid reefer_pre_cool_c_val readings within [0, 6] C', () => {
    const res = checkReeferPreCoolC({ targetId: 'coldstorage-26-a', reading: 3.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 6 and validates bounds', () => {
    expect(checkReeferPreCoolC({ targetId: 'coldstorage-26-b', reading: 10.0 }).passed).toBe(false);
    expect(() => checkReeferPreCoolC({ targetId: '', reading: 3.0 })).toThrow('targetId');
    expect(() => checkReeferPreCoolC({ targetId: 'coldstorage-26-c', reading: -2 })).toThrow('reefer_pre_cool_c_val');
  });
});
