import { checkDefrostSpikeCap } from '../../modules/sprint26/defrost-spike-cap';

describe('checkDefrostSpikeCap', () => {
  it('passes valid defrost_spike_cap_val readings within [5, 20] mins', () => {
    const res = checkDefrostSpikeCap({ targetId: 'coldstorage-26-a', reading: 12.5 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 20 and validates bounds', () => {
    expect(checkDefrostSpikeCap({ targetId: 'coldstorage-26-b', reading: 24.0 }).passed).toBe(false);
    expect(() => checkDefrostSpikeCap({ targetId: '', reading: 12.5 })).toThrow('targetId');
    expect(() => checkDefrostSpikeCap({ targetId: 'coldstorage-26-c', reading: -2 })).toThrow('defrost_spike_cap_val');
  });
});
