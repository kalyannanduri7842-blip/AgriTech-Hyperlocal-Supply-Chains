import { verifyDockPreCoolMins } from '../../modules/sprint100/dock-pre-cool-mins';

describe('verifyDockPreCoolMins', () => {
  it('passes valid dock_pre_cool_mins_val inside [10, 35] minutes', () => {
    const res = verifyDockPreCoolMins({ subjectId: 'hubs-100-a', measured: 22.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 35 and invalid inputs', () => {
    expect(verifyDockPreCoolMins({ subjectId: 'hubs-100-b', measured: 41.25 }).passed).toBe(false);
    expect(() => verifyDockPreCoolMins({ subjectId: '', measured: 22.5 })).toThrow('subjectId');
    expect(() => verifyDockPreCoolMins({ subjectId: 'hubs-100-c', measured: -3 })).toThrow('dock_pre_cool_mins_val');
  });
});
