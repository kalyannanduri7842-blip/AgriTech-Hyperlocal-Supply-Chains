import { checkVillageTurnaround } from '../../modules/sprint26/village-turnaround';

describe('checkVillageTurnaround', () => {
  it('passes valid village_turnaround_val readings within [5, 25] minutes', () => {
    const res = checkVillageTurnaround({ targetId: 'dispatch-26-a', reading: 15.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 25 and validates bounds', () => {
    expect(checkVillageTurnaround({ targetId: 'dispatch-26-b', reading: 30.0 }).passed).toBe(false);
    expect(() => checkVillageTurnaround({ targetId: '', reading: 15.0 })).toThrow('targetId');
    expect(() => checkVillageTurnaround({ targetId: 'dispatch-26-c', reading: -2 })).toThrow('village_turnaround_val');
  });
});
