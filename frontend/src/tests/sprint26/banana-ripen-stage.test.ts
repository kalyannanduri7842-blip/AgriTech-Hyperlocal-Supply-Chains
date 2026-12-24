import { checkBananaRipenStage } from '../../modules/sprint26/banana-ripen-stage';

describe('checkBananaRipenStage', () => {
  it('passes valid banana_ripen_stage_val readings within [3, 5] color_idx', () => {
    const res = checkBananaRipenStage({ targetId: 'inventory-26-a', reading: 4.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 5 and validates bounds', () => {
    expect(checkBananaRipenStage({ targetId: 'inventory-26-b', reading: 9.0 }).passed).toBe(false);
    expect(() => checkBananaRipenStage({ targetId: '', reading: 4.0 })).toThrow('targetId');
    expect(() => checkBananaRipenStage({ targetId: 'inventory-26-c', reading: -2 })).toThrow('banana_ripen_stage_val');
  });
});
